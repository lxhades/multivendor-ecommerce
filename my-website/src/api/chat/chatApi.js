import axiosClient from "../axiosClient.js";

const base = "/api/chats";
const item = (id) => `${base}/${encodeURIComponent(id)}`;
const unwrap = async (request) => (await request).data.data;

export const openConversation = (shopId) => unwrap(axiosClient.post(base, { shopId }));
export const getConversations = (side, options) => unwrap(axiosClient.get(base, { ...options, params: { side } }));
export const getConversation = (id, options) => unwrap(axiosClient.get(item(id), options));
export const getMessages = (id, params, options) => unwrap(axiosClient.get(`${item(id)}/messages`, { ...options, params }));
export const sendMessage = (id, clientId, content) => unwrap(axiosClient.post(`${item(id)}/messages`, { clientId, content }));
export const markConversationRead = (id) => unwrap(axiosClient.post(`${item(id)}/read`));
export const getUnreadMessages = (options) => unwrap(axiosClient.get(`${base}/unread`, options));
