import request from './request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  getCurrentUser: () => request.get('/auth/me'),
  updateProfile: (data) => request.put('/users/me', data)
}

export const clubApi = {
  getList: (category) => request.get('/clubs', { params: { category } }),
  getDetail: (id) => request.get(`/clubs/${id}`),
  create: (data) => request.post('/clubs', data),
  update: (id, data) => request.put(`/clubs/${id}`, data),
  delete: (id) => request.delete(`/clubs/${id}`)
}

export const activityApi = {
  getList: (params) => request.get('/activities', { params }),
  getDetail: (id) => request.get(`/activities/${id}`),
  create: (data) => request.post('/activities', data),
  update: (id, data) => request.put(`/activities/${id}`, data),
  delete: (id) => request.delete(`/activities/${id}`),
  approve: (id, status, rejectReason) => 
    request.put(`/activities/${id}/approve`, null, { params: { status, rejectReason } })
}

export const venueApi = {
  getList: (area) => request.get('/venues', { params: { area } }),
  getDetail: (id) => request.get(`/venues/${id}`),
  create: (data) => request.post('/venues', data),
  update: (id, data) => request.put(`/venues/${id}`, data),
  delete: (id) => request.delete(`/venues/${id}`)
}

export const reservationApi = {
  getList: (params) => request.get('/reservations', { params }),
  getDetail: (id) => request.get(`/reservations/${id}`),
  create: (data) => request.post('/reservations', data),
  approve: (id, status, rejectReason) =>
    request.put(`/reservations/${id}/approve`, null, { params: { status, rejectReason } }),
  cancel: (id) => request.put(`/reservations/${id}/cancel`)
}

export const financeApi = {
  getList: (params) => request.get('/finances', { params }),
  getDetail: (id) => request.get(`/finances/${id}`),
  create: (data) => request.post('/finances', data),
  approve: (id, status, rejectReason, approverId) =>
    request.put(`/finances/${id}/approve`, null, { params: { status, rejectReason, approverId } })
}

export const messageApi = {
  getList: (params) => request.get('/messages', { params }),
  getUnreadCount: () => request.get('/messages/unread-count'),
  markAsRead: (id) => request.put(`/messages/${id}/read`),
  send: (data) => request.post('/messages/send', data)
}

export const logApi = {
  getList: (params) => request.get('/logs', { params }),
  add: (data) => request.post('/logs', data),
  clear: () => request.delete('/logs/clear')
}

export const registrationApi = {
  getMy: (params) => request.get('/registrations/my', { params }),
  getList: (params) => request.get('/registrations', { params }),
  register: (data) => request.post('/registrations', data),
  cancel: (id) => request.put(`/registrations/${id}/cancel`),
  checkIn: (id) => request.put(`/registrations/${id}/checkin`),
  checkStatus: (activityId) => request.get(`/registrations/check/${activityId}`)
}
