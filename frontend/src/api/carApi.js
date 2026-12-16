import api from './client';

export const getCars = async () => {
  const response = await api.get('/cars');
  return response.data;
};