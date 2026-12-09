// All requests go through the API Gateway.
export const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8085'

export class ApiError extends Error {
  constructor(status, message) {
    super(message)
    this.status = status
  }
}

/** Spring (ProblemDetail), NestJS and Gateway errors all carry a readable message. */
function messageOf(status, data) {
  if (data && typeof data === 'object') {
    const text = data.detail ?? data.message ?? data.error ?? data.title
    if (text) return Array.isArray(text) ? text.join(', ') : String(text)
  }
  if (status === 503) return 'Service unavailable (not registered in Eureka yet?)'
  return `HTTP ${status}`
}

export async function request(path, { method = 'GET', body, params } = {}) {
  const url = new URL(API_URL + path)
  for (const [key, value] of Object.entries(params ?? {})) {
    if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, value)
  }
  let response
  try {
    response = await fetch(url, {
      method,
      headers: body !== undefined ? { 'Content-Type': 'application/json' } : undefined,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError(0, `Cannot reach the Gateway at ${API_URL}`)
  }
  if (response.status === 204) return null
  const text = await response.text()
  let data = text
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    /* not JSON */
  }
  if (!response.ok) throw new ApiError(response.status, messageOf(response.status, data))
  return data
}

export function crud(base) {
  return {
    list: (params) => request(base, { params }),
    get: (id) => request(`${base}/${id}`),
    create: (body) => request(base, { method: 'POST', body }),
    update: (id, body) => request(`${base}/${id}`, { method: 'PUT', body }),
    remove: (id) => request(`${base}/${id}`, { method: 'DELETE' }),
  }
}
