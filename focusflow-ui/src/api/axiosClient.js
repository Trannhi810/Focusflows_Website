import axios from 'axios';

const axiosClient = axios.create({
  baseURL: 'http://localhost:8081/api', // Backend Spring Boot API
  headers: {
    'Content-Type': 'application/json',
  },
});

export default axiosClient;
