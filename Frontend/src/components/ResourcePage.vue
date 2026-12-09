<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ensureLookup, lookupLabel, lookupOptions } from '../api/lookups.js'

const props = defineProps({ resource: { type: Object, required: true } })
const router = useRouter()

const rows = ref([])
const loading = ref(false)
const error = ref('')
const notice = ref('')
const filters = reactive({})

// form (create / edit)
const showForm = ref(false)
const editingId = ref(null)
const form = reactive({})
const formError = ref('')
const saving = ref(false)

const lookupNames = computed(() => {
  const names = new Set()
  for (const f of [...(props.resource.fields ?? []), ...(props.resource.filters ?? [])]) {
    if (f.lookup) names.add(f.lookup)
  }
  for (const c of props.resource.columns) if (c.lookup) names.add(c.lookup)
  return [...names]
})

const canCreate = computed(() => !!props.resource.api.create && !!props.resource.fields)
const canEdit = computed(() => !!props.resource.api.update && !!props.resource.fields)
const canDelete = computed(() => !!props.resource.api.remove)

function optionsOf(field) {
  return field.lookup ? lookupOptions(field.lookup) : (field.options ?? [])
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const params = {}
    for (const f of props.resource.filters ?? []) {
      const v = filters[f.key]
      if (f.type === 'checkbox') {
        if (v) params[f.key] = 'true'
      } else if (v !== '' && v !== undefined && v !== null) params[f.key] = v
    }
    rows.value = (await props.resource.api.list(params)) ?? []
  } catch (e) {
    rows.value = []
    error.value = e.message
  } finally {
    loading.value = false
  }
}

async function init() {
  rows.value = []
  error.value = ''
  notice.value = ''
  for (const key of Object.keys(filters)) delete filters[key]
  for (const f of props.resource.filters ?? []) filters[f.key] = f.type === 'checkbox' ? false : ''
  await Promise.all(lookupNames.value.map((n) => ensureLookup(n, true)))
  await load()
}

function toLocalInput(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function openForm(row) {
  formError.value = ''
  editingId.value = row ? row.id : null
  for (const key of Object.keys(form)) delete form[key]
  for (const f of props.resource.fields) {
    if (row) {
      const v = row[f.key]
      form[f.key] = f.type === 'datetime' ? toLocalInput(v) : (v ?? (f.type === 'checkbox' ? false : ''))
    } else {
      form[f.key] = f.default ?? (f.type === 'checkbox' ? false : '')
    }
  }
  showForm.value = true
}

function payload() {
  const body = {}
  for (const f of props.resource.fields) {
    const v = form[f.key]
    if (f.type === 'checkbox') body[f.key] = !!v
    else if (v === '' || v === null || v === undefined) body[f.key] = null
    else if (f.type === 'number' || f.valueType === 'number') body[f.key] = Number(v)
    else if (f.type === 'datetime') body[f.key] = new Date(v).toISOString()
    else body[f.key] = v
  }
  return body
}

async function save() {
  saving.value = true
  formError.value = ''
  try {
    if (editingId.value === null) await props.resource.api.create(payload())
    else await props.resource.api.update(editingId.value, payload())
    showForm.value = false
    notice.value = editingId.value === null ? 'Created' : 'Saved'
    for (const n of lookupNames.value) ensureLookup(n, true)
    await load()
  } catch (e) {
    formError.value = e.message
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  if (!window.confirm(`Delete #${row.id} ?`)) return
  error.value = ''
  try {
    await props.resource.api.remove(row.id)
    notice.value = 'Deleted'
    for (const n of lookupNames.value) ensureLookup(n, true)
    await load()
  } catch (e) {
    error.value = e.message
  }
}

async function runAction(action, row) {
  if (action.go) return router.push(action.go(row))
  error.value = ''
  try {
    await action.run(row)
    notice.value = action.done ?? 'Done'
    await load()
  } catch (e) {
    error.value = e.message
  }
}

function cell(row, col) {
  const v = row[col.key]
  if (v === null || v === undefined || v === '') return '-'
  if (col.lookup) return lookupLabel(col.lookup, v)
  if (typeof v === 'boolean') return v ? 'Yes' : 'No'
  if (typeof v === 'string' && /^\d{4}-\d\d-\d\dT/.test(v)) return v.replace('T', ' ').slice(0, 16)
  return v
}

onMounted(init)
watch(() => props.resource, init)
</script>

<template>
  <section>
    <header class="page-head">
      <h1>{{ resource.title }}</h1>
      <div class="head-actions">
        <button class="btn" @click="load">Refresh</button>
        <button v-if="canCreate" class="btn primary" @click="openForm(null)">+ New</button>
      </div>
    </header>

    <div v-if="resource.filters?.length" class="filters">
      <label v-for="f in resource.filters" :key="f.key" class="filter">
        <span>{{ f.label }}</span>
        <input v-if="f.type === 'checkbox'" v-model="filters[f.key]" type="checkbox" @change="load" />
        <input v-else-if="f.type === 'date'" v-model="filters[f.key]" type="date" @change="load" />
        <select v-else v-model="filters[f.key]" @change="load">
          <option value="">All</option>
          <option v-for="o in optionsOf(f)" :key="o.value" :value="o.value">{{ o.label }}</option>
        </select>
      </label>
    </div>

    <p v-if="error" class="banner error">{{ error }}</p>
    <p v-if="notice" class="banner ok" @click="notice = ''">{{ notice }}</p>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th v-for="c in resource.columns" :key="c.key">{{ c.label }}</th>
            <th v-if="canEdit || canDelete || resource.actions" class="actions-col">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading"><td :colspan="resource.columns.length + 1" class="muted">Loading...</td></tr>
          <tr v-else-if="!rows.length">
            <td :colspan="resource.columns.length + 1" class="muted">No data</td>
          </tr>
          <tr v-for="row in rows" v-else :key="row.id">
            <td v-for="c in resource.columns" :key="c.key">
              <span v-if="c.badge && row[c.key]" class="badge" :class="'b-' + String(row[c.key]).toLowerCase()">
                {{ row[c.key] }}
              </span>
              <span v-else>{{ cell(row, c) }}</span>
            </td>
            <td v-if="canEdit || canDelete || resource.actions" class="actions-col">
              <template v-for="a in resource.actions ?? []" :key="a.label">
                <button v-if="!a.show || a.show(row)" class="btn small" @click="runAction(a, row)">
                  {{ a.label }}
                </button>
              </template>
              <button v-if="canEdit" class="btn small" @click="openForm(row)">Edit</button>
              <button v-if="canDelete" class="btn small danger" @click="remove(row)">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showForm" class="modal-backdrop" @click.self="showForm = false">
      <form class="modal" @submit.prevent="save">
        <h2>{{ editingId === null ? 'New' : 'Edit #' + editingId }} - {{ resource.title }}</h2>
        <label v-for="f in resource.fields" :key="f.key" class="field" :class="{ check: f.type === 'checkbox' }">
          <span>{{ f.label }}<b v-if="f.required"> *</b></span>
          <input v-if="f.type === 'checkbox'" v-model="form[f.key]" type="checkbox" />
          <select v-else-if="f.type === 'select'" v-model="form[f.key]" :required="f.required">
            <option v-if="!f.required || editingId === null" value="">-</option>
            <option v-for="o in optionsOf(f)" :key="o.value" :value="o.value">{{ o.label }}</option>
          </select>
          <input
            v-else
            v-model="form[f.key]"
            :type="f.type === 'datetime' ? 'datetime-local' : f.type"
            :step="f.step"
            :required="f.required"
            :placeholder="f.placeholder"
          />
        </label>
        <p v-if="formError" class="banner error">{{ formError }}</p>
        <div class="modal-actions">
          <button type="button" class="btn" @click="showForm = false">Cancel</button>
          <button type="submit" class="btn primary" :disabled="saving">{{ saving ? 'Saving...' : 'Save' }}</button>
        </div>
      </form>
    </div>
  </section>
</template>
