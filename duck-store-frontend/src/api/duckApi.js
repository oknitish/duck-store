import axiosClient from './axiosClient';

export const getAllDucks = (direction = 'desc', signal) =>
    axiosClient.get('/ducks', { params: { direction }, signal });

export const addDuck = (data) =>
    axiosClient.post('/ducks', data);

export const updateDuck = (id, data) =>
    axiosClient.put(`/ducks/${id}`, data);

export const deleteDuck = (id) =>
    axiosClient.delete(`/ducks/${id}`);