import axios from 'axios';

const API_URL = 'http://localhost:8095/api';

const api = axios.create({
    baseURL: API_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response && error.response.status === 401) {
            if (window.location.pathname !== '/login' && window.location.pathname !== '/') {
                localStorage.clear();
                window.location.href = '/login';
            }
        }
        return Promise.reject(error);
    }
);

export const authService = {
    login: (creds) => api.post('/auth/login', creds),
    register: (data) => api.post('/auth/register', data),
    logout: () => {
        localStorage.clear();
        window.location.href = '/login';
    }
};

export const userService = {
    getAllUsers: () => api.get('/users'),
    updateUser: (id, data) => api.put(`/users/${id}`, data),
    deactivateUser: (id) => api.delete(`/users/${id}`),
    deleteUser: (id) => api.delete(`/users/${id}/hard`),
    reactivateUser: (id) => api.put(`/users/${id}/reactivate`),
    promoteUser: (targetId, promoterId) => api.post(`/users/${targetId}/promote`, { promoterId }),
    demoteUser: (targetId, demoterId) => api.post(`/users/${targetId}/demote`, { demoterId })
};

//  Daily Task Sheet Service
export const taskSheetService = {
    createTaskSheet: (data) => api.post('/task-sheets', data),
    getMyTaskSheets: () => api.get('/task-sheets/my-tasks'),
    getTaskSheetById: (id) => api.get(`/task-sheets/${id}`),
    updateTaskSheet: (id, data) => api.put(`/task-sheets/${id}`, data),
    submitTaskSheet: (id) => api.post(`/task-sheets/${id}/submit`),
    deleteTaskSheet: (id) => api.delete(`/task-sheets/${id}`),
    
    // Manager functions
    getPendingApprovals: () => api.get('/task-sheets/pending-approvals'),
    approveTaskSheet: (id, managerComments) => api.post(`/task-sheets/${id}/approve`, { managerComments }),
    rejectTaskSheet: (id, managerComments) => api.post(`/task-sheets/${id}/reject`, { managerComments })
};

export default api;
