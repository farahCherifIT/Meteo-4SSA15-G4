import {
  airReadingsApi, citiesApi, forecastsApi, measurementsApi, notificationsApi,
  pollutantsApi, risksApi, rulesApi, sensorsApi, stationsApi, usersApi,
} from '../api/services.js'
import * as E from './enums.js'

// Each resource describes one page: table columns, create/edit form, filters, row actions.
// "lookup" turns an id into a choice among the records of another service.

export const cities = {
  title: 'Cities', api: citiesApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'name', label: 'Name' }, { key: 'country', label: 'Country' },
    { key: 'region', label: 'Region' }, { key: 'latitude', label: 'Latitude' },
    { key: 'longitude', label: 'Longitude' }, { key: 'timezone', label: 'Timezone' },
  ],
  fields: [
    { key: 'name', label: 'Name', type: 'text', required: true },
    { key: 'country', label: 'Country', type: 'text', required: true },
    { key: 'region', label: 'Region', type: 'text' },
    { key: 'latitude', label: 'Latitude (-90..90)', type: 'number', step: 'any', required: true },
    { key: 'longitude', label: 'Longitude (-180..180)', type: 'number', step: 'any', required: true },
    { key: 'timezone', label: 'Timezone', type: 'text', placeholder: 'Africa/Tunis' },
  ],
}

export const stations = {
  title: 'Stations', api: stationsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'code', label: 'Code' }, { key: 'name', label: 'Name' },
    { key: 'cityId', label: 'City', lookup: 'cities' }, { key: 'status', label: 'Status', badge: true },
    { key: 'latitude', label: 'Lat' }, { key: 'longitude', label: 'Lon' },
    { key: 'altitude', label: 'Alt (m)' }, { key: 'installedAt', label: 'Installed' },
  ],
  filters: [{ key: 'cityId', label: 'City', type: 'select', lookup: 'cities' }],
  fields: [
    { key: 'code', label: 'Code', type: 'text', required: true },
    { key: 'name', label: 'Name', type: 'text', required: true },
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities', valueType: 'number', required: true },
    { key: 'status', label: 'Status', type: 'select', options: E.StationStatus, default: 'ACTIVE', required: true },
    { key: 'latitude', label: 'Latitude', type: 'number', step: 'any', required: true },
    { key: 'longitude', label: 'Longitude', type: 'number', step: 'any', required: true },
    { key: 'altitude', label: 'Altitude (m)', type: 'number', step: 'any' },
    { key: 'installedAt', label: 'Installed at', type: 'date' },
  ],
}

export const sensors = {
  title: 'Sensors', api: sensorsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'type', label: 'Type' }, { key: 'model', label: 'Model' },
    { key: 'unit', label: 'Unit' }, { key: 'status', label: 'Status', badge: true },
    { key: 'stationId', label: 'Station', lookup: 'stations' }, { key: 'installedAt', label: 'Installed' },
  ],
  filters: [{ key: 'stationId', label: 'Station', type: 'select', lookup: 'stations' }],
  fields: [
    { key: 'type', label: 'Type', type: 'select', options: E.SensorType, required: true },
    { key: 'model', label: 'Model', type: 'text' },
    { key: 'unit', label: 'Unit', type: 'text', required: true, placeholder: 'C, %, hPa, km/h, mm' },
    { key: 'status', label: 'Status', type: 'select', options: E.SensorStatus, default: 'WORKING', required: true },
    { key: 'installedAt', label: 'Installed at', type: 'date' },
    { key: 'stationId', label: 'Station', type: 'select', lookup: 'stations', valueType: 'number', required: true },
  ],
}

export const measurements = {
  title: 'Measurements', api: measurementsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'stationId', label: 'Station', lookup: 'stations' },
    { key: 'cityId', label: 'City', lookup: 'cities' }, { key: 'timestamp', label: 'Time' },
    { key: 'temperature', label: 'Temp' }, { key: 'humidity', label: 'Humidity' },
    { key: 'pressure', label: 'Pressure' }, { key: 'windSpeed', label: 'Wind' },
    { key: 'windDirection', label: 'Dir' }, { key: 'rainfall', label: 'Rain' }, { key: 'source', label: 'Source' },
  ],
  filters: [
    { key: 'stationId', label: 'Station', type: 'select', lookup: 'stations' },
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities' },
  ],
  fields: [
    { key: 'stationId', label: 'Station', type: 'select', lookup: 'stations', valueType: 'number', required: true },
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities', valueType: 'number', required: true },
    { key: 'timestamp', label: 'Time (empty = now)', type: 'datetime' },
    { key: 'temperature', label: 'Temperature', type: 'number', step: 'any' },
    { key: 'humidity', label: 'Humidity (0..100)', type: 'number', step: 'any' },
    { key: 'pressure', label: 'Pressure', type: 'number', step: 'any' },
    { key: 'windSpeed', label: 'Wind speed', type: 'number', step: 'any' },
    { key: 'windDirection', label: 'Wind direction (0..360)', type: 'number', step: 1 },
    { key: 'rainfall', label: 'Rainfall', type: 'number', step: 'any' },
    { key: 'source', label: 'Source', type: 'select', options: E.MeasurementSource, default: 'MANUAL', required: true },
  ],
}

export const forecasts = {
  title: 'Forecasts', api: forecastsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'cityId', label: 'City', lookup: 'cities' },
    { key: 'forecastDate', label: 'Date' }, { key: 'minTemp', label: 'Min' }, { key: 'maxTemp', label: 'Max' },
    { key: 'humidity', label: 'Humidity' }, { key: 'windSpeed', label: 'Wind' },
    { key: 'precipitationProbability', label: 'Rain %' }, { key: 'condition', label: 'Condition', badge: true },
    { key: 'source', label: 'Source' },
  ],
  filters: [
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities' },
    { key: 'date', label: 'Date', type: 'date' },
  ],
  fields: [
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities', valueType: 'number', required: true },
    { key: 'forecastDate', label: 'Date', type: 'date', required: true },
    { key: 'minTemp', label: 'Min temperature', type: 'number', step: 'any', required: true },
    { key: 'maxTemp', label: 'Max temperature', type: 'number', step: 'any', required: true },
    { key: 'humidity', label: 'Humidity (0..100)', type: 'number', step: 'any' },
    { key: 'windSpeed', label: 'Wind speed', type: 'number', step: 'any' },
    { key: 'precipitationProbability', label: 'Rain probability (0..100)', type: 'number', step: 1 },
    { key: 'condition', label: 'Condition', type: 'select', options: E.WeatherCondition, required: true },
    { key: 'source', label: 'Source (empty = MANUAL)', type: 'text' },
  ],
}

export const rules = {
  title: 'Risk rules', api: rulesApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'name', label: 'Name' }, { key: 'riskType', label: 'Risk' },
    { key: 'measureType', label: 'Measure' }, { key: 'operator', label: 'Operator' },
    { key: 'threshold', label: 'Threshold' }, { key: 'level', label: 'Level', badge: true },
    { key: 'active', label: 'Active' }, { key: 'cityId', label: 'City', lookup: 'cities' },
    { key: 'createdBy', label: 'Created by', lookup: 'users' },
  ],
  filters: [
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities' },
    { key: 'active', label: 'Active', type: 'select', options: E.YesNo },
  ],
  fields: [
    { key: 'name', label: 'Name', type: 'text', required: true },
    { key: 'riskType', label: 'Risk type', type: 'select', options: E.RiskType, required: true },
    { key: 'measureType', label: 'Measure', type: 'select', options: E.MeasureType, required: true },
    { key: 'operator', label: 'Operator', type: 'select', options: E.ComparisonOperator, required: true },
    { key: 'threshold', label: 'Threshold', type: 'number', step: 'any', required: true },
    { key: 'level', label: 'Level', type: 'select', options: E.RiskLevel, required: true },
    { key: 'active', label: 'Active', type: 'checkbox', default: true },
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities', valueType: 'number', required: true },
    { key: 'createdBy', label: 'Created by', type: 'select', lookup: 'users', valueType: 'number', required: true },
  ],
}

export const risks = {
  title: 'Risks', api: risksApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'riskType', label: 'Risk' }, { key: 'level', label: 'Level', badge: true },
    { key: 'status', label: 'Status', badge: true }, { key: 'message', label: 'Message' },
    { key: 'measuredValue', label: 'Value' }, { key: 'detectedAt', label: 'Detected' },
    { key: 'resolvedAt', label: 'Resolved' }, { key: 'cityId', label: 'City', lookup: 'cities' },
    { key: 'stationId', label: 'Station', lookup: 'stations' }, { key: 'ruleId', label: 'Rule', lookup: 'rules' },
  ],
  filters: [
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities' },
    { key: 'status', label: 'Status', type: 'select', options: E.RiskStatus },
  ],
  fields: [
    { key: 'riskType', label: 'Risk type', type: 'select', options: E.RiskType, required: true },
    { key: 'level', label: 'Level', type: 'select', options: E.RiskLevel, required: true },
    { key: 'status', label: 'Status', type: 'select', options: E.RiskStatus, default: 'ACTIVE' },
    { key: 'message', label: 'Message', type: 'text' },
    { key: 'measuredValue', label: 'Measured value', type: 'number', step: 'any', required: true },
    { key: 'cityId', label: 'City', type: 'select', lookup: 'cities', valueType: 'number', required: true },
    { key: 'stationId', label: 'Station', type: 'select', lookup: 'stations', valueType: 'number', required: true },
    { key: 'ruleId', label: 'Rule', type: 'select', lookup: 'rules', valueType: 'number', required: true },
  ],
  actions: [
    {
      label: 'Resolve',
      show: (row) => row.status === 'ACTIVE',
      run: (row) => risksApi.resolve(row.id),
      done: 'Risk resolved',
    },
  ],
}

export const users = {
  title: 'Users', api: usersApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'firstName', label: 'First name' }, { key: 'lastName', label: 'Last name' },
    { key: 'email', label: 'Email' }, { key: 'phoneNumber', label: 'Phone' }, { key: 'role', label: 'Role', badge: true },
    { key: 'enabled', label: 'Enabled' }, { key: 'createdAt', label: 'Created' },
  ],
  fields: [
    { key: 'firstName', label: 'First name', type: 'text', required: true },
    { key: 'lastName', label: 'Last name', type: 'text', required: true },
    { key: 'email', label: 'Email', type: 'email', required: true },
    { key: 'phoneNumber', label: 'Phone', type: 'text' },
    { key: 'role', label: 'Role', type: 'select', options: E.Role, default: 'USER' },
    { key: 'enabled', label: 'Enabled', type: 'checkbox', default: true },
  ],
  actions: [{ label: 'Preferences & favorites', go: (row) => `/users/${row.id}` }],
}

export const notifications = {
  title: 'Notifications', api: notificationsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'userId', label: 'User', lookup: 'users' }, { key: 'riskId', label: 'Risk' },
    { key: 'type', label: 'Type' }, { key: 'channel', label: 'Channel' }, { key: 'message', label: 'Message' },
    { key: 'status', label: 'Status', badge: true }, { key: 'read', label: 'Read' }, { key: 'sentAt', label: 'Sent' },
  ],
  filters: [
    { key: 'userId', label: 'User', type: 'select', lookup: 'users' },
    { key: 'unread', label: 'Unread only', type: 'checkbox' },
  ],
  actions: [
    {
      label: 'Mark read',
      show: (row) => !row.read,
      run: (row) => notificationsApi.markAsRead(row.id),
      done: 'Marked as read',
    },
  ],
}

export const airReadings = {
  title: 'Air quality readings', api: airReadingsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'city', label: 'City' }, { key: 'aqi', label: 'AQI' },
    { key: 'level', label: 'Level', badge: true }, { key: 'pm25', label: 'PM2.5' }, { key: 'pm10', label: 'PM10' },
    { key: 'no2', label: 'NO2' }, { key: 'o3', label: 'O3' }, { key: 'measuredAt', label: 'Measured' },
  ],
  // The level (BON, MOYEN, MAUVAIS...) and the date are computed by air-quality-service.
  fields: [
    { key: 'city', label: 'City (same name as in Cities, for the AQI > 150 alert)', type: 'text', required: true, placeholder: 'Tunis' },
    { key: 'aqi', label: 'AQI (0..500)', type: 'number', step: 1, required: true },
    { key: 'pm25', label: 'PM2.5 (ug/m3)', type: 'number', step: 'any', default: 0 },
    { key: 'pm10', label: 'PM10 (ug/m3)', type: 'number', step: 'any', default: 0 },
    { key: 'no2', label: 'NO2 (ug/m3)', type: 'number', step: 'any', default: 0 },
    { key: 'o3', label: 'O3 (ug/m3)', type: 'number', step: 'any', default: 0 },
  ],
}

export const pollutants = {
  title: 'Pollutant thresholds', api: pollutantsApi,
  columns: [
    { key: 'id', label: 'ID' }, { key: 'code', label: 'Code' }, { key: 'name', label: 'Name' },
    { key: 'unit', label: 'Unit' }, { key: 'alertThreshold', label: 'Alert threshold' },
    { key: 'description', label: 'Description' },
  ],
  fields: [
    { key: 'code', label: 'Code (unique)', type: 'text', required: true, placeholder: 'SO2' },
    { key: 'name', label: 'Name', type: 'text', required: true },
    { key: 'unit', label: 'Unit', type: 'text', default: 'ug/m3' },
    { key: 'alertThreshold', label: 'Alert threshold', type: 'number', step: 'any', default: 0 },
    { key: 'description', label: 'Description', type: 'text' },
  ],
}
