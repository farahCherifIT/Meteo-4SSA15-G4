import { crud, request } from './http.js'

// station-service
export const citiesApi = crud('/stations/cities')
export const stationsApi = crud('/stations')
export const sensorsApi = crud('/stations/sensors')

// user-service
export const usersApi = {
  ...crud('/users'),
  getPreference: (id) => request(`/users/${id}/preference`),
  savePreference: (id, body) => request(`/users/${id}/preference`, { method: 'PUT', body }),
  getFavorites: (id) => request(`/users/${id}/favorites`),
  addFavorite: (id, cityId) => request(`/users/${id}/favorites`, { method: 'POST', body: { cityId } }),
  removeFavorite: (id, favoriteId) => request(`/users/${id}/favorites/${favoriteId}`, { method: 'DELETE' }),
}

// user-service : authentication
export const authApi = {
  login: (email, password) => request('/users/auth/login', { method: 'POST', body: { email, password } }),
  register: (body) => request('/users/auth/register', { method: 'POST', body }),
  forgotPassword: (email) => request('/users/auth/forgot-password', { method: 'POST', body: { email } }),
  resetPassword: (body) => request('/users/auth/reset-password', { method: 'POST', body }),
  changePassword: (id, body) => request(`/users/${id}/password`, { method: 'PUT', body }),
}

// forecast-service, measurement-service
export const forecastsApi = crud('/forecasts')
export const measurementsApi = crud('/measurements')

// risque-service
export const rulesApi = crud('/risque/rules')
export const risksApi = {
  ...crud('/risque/risks'),
  resolve: (id) => request(`/risque/risks/${id}/resolve`, { method: 'PATCH' }),
}

// notification-service
export const notificationsApi = {
  list: (params) => request('/notifications', { params }),
  markAsRead: (id) => request(`/notifications/${id}/read`, { method: 'PATCH' }),
  remove: (id) => request(`/notifications/${id}`, { method: 'DELETE' }),
}

// air-quality-service (CRUD mesures et polluants)
export const airReadingsApi = crud('/api/air-quality/measurements')
export const pollutantsApi = crud('/api/air-quality/pollutants')
export const airByCity = (city) => request(`/api/air-quality/measurements/city/${encodeURIComponent(city)}`)
