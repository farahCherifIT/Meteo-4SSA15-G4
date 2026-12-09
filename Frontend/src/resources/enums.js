const list = (...values) => values.map((v) => ({ value: v, label: v }))

export const StationStatus = list('ACTIVE', 'INACTIVE', 'MAINTENANCE')
export const SensorType = list('TEMPERATURE', 'HUMIDITY', 'PRESSURE', 'WIND', 'RAINFALL')
export const SensorStatus = list('WORKING', 'FAULTY', 'OFFLINE')
export const MeasurementSource = list('SENSOR', 'EXTERNAL_API', 'MANUAL')
export const WeatherCondition = list('SUNNY', 'CLOUDY', 'RAINY', 'STORMY', 'SNOWY', 'FOGGY', 'WINDY')
export const RiskType = list('HEATWAVE', 'COLD_WAVE', 'STORM', 'HIGH_WIND', 'HEAVY_RAIN', 'FLOOD', 'DROUGHT')
export const RiskLevel = list('LOW', 'MODERATE', 'HIGH', 'CRITICAL')
export const RiskStatus = list('ACTIVE', 'RESOLVED')
export const MeasureType = list('TEMPERATURE', 'HUMIDITY', 'PRESSURE', 'WIND', 'RAINFALL')
export const ComparisonOperator = list('GREATER_THAN', 'GREATER_OR_EQUAL', 'LESS_THAN', 'LESS_OR_EQUAL')
export const Role = list('USER', 'ADMIN')
export const TemperatureUnit = list('CELSIUS', 'FAHRENHEIT')
export const YesNo = [
  { value: 'true', label: 'Yes' },
  { value: 'false', label: 'No' },
]
