
import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Attach JWT token automatically to authenticated requests
api.interceptors.request.use(
  (config) => {
    const token = sessionStorage.getItem("accessToken");

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

// Handle API errors consistently
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!error.response) {
      console.error("Backend server is unavailable.");
    }

    return Promise.reject(error);
  }
);

export default api;
