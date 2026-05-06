import axios from 'axios';

// All requests go through the Vite proxy to localhost:8080
const api = axios.create({
  baseURL: '/api',
});

// ===================== AUTH =====================
export const authApi = {
  register: (username, password) =>
    api.post('/auth/register', { username, password }).then(r => r.data),

  login: (username, password) =>
    api.post('/auth/login', { username, password }).then(r => r.data),
};

// ===================== USERS =====================
export const userApi = {
  listAll: () => api.get('/users').then(r => r.data),
};

// ===================== CHATS =====================
export const chatApi = {
  create: (name, creatorId, memberIds) =>
    api.post('/chats', { name, creatorId, memberIds }).then(r => r.data),

  getUserChats: (userId) =>
    api.get('/chats', { params: { userId } }).then(r => r.data),

  getChat: (chatId) =>
    api.get(`/chats/${chatId}`).then(r => r.data),

  // ----- MESSAGES -----
  sendMessage: (chatId, senderId, content, photoFile) => {
    const formData = new FormData();
    if (content) formData.append('content', content);
    if (photoFile) formData.append('photo', photoFile);
    formData.append('senderId', senderId);
    // Don't set Content-Type manually — let the browser add the boundary.
    return api.post(`/chats/${chatId}/messages`, formData).then(r => r.data);
  },

  getMessages: (chatId) =>
    api.get(`/chats/${chatId}/messages`).then(r => r.data),

  // Returns a URL the browser can put into <img src=...>
  getPhotoUrl: (messageId) => `/api/chats/messages/${messageId}/photo`,

  // ----- PIN CODE (the bug fix is here) -----
  // Pass an OBJECT, not a string. axios serializes objects as JSON,
  // which matches the @RequestBody expectation on the backend.
  setPin: (chatId, pinCode) =>
    api.post(`/chats/${chatId}/pin`, { pinCode }).then(r => r.data),

  verifyPin: (chatId, pinCode) =>
    api.post(`/chats/${chatId}/pin/verify`, { pinCode }).then(r => r.data),

  removePin: (chatId) =>
    api.delete(`/chats/${chatId}/pin`).then(r => r.data),
};

// Helper to extract a friendly error message
export const errMsg = (err) =>
  err?.response?.data?.message || err?.message || 'Unknown error';
