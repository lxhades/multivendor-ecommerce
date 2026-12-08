import axiosClient from "../axiosClient.js";

const base = "/api/payments";
const item = (checkoutId) => `${base}/checkouts/${encodeURIComponent(checkoutId)}`;
const unwrap = async (request) => (await request).data.data;

export const getPayment = (checkoutId, options) => unwrap(axiosClient.get(item(checkoutId), options));
export const startPayment = (checkoutId) => unwrap(axiosClient.post(`${item(checkoutId)}/attempts`));
export const getRefunds = (status, options) => unwrap(axiosClient.get(`${base}/admin/refunds`, { ...options, params: { status } }));
export const completeRefund = (id, transferReference) =>
  unwrap(axiosClient.post(`${base}/admin/refunds/${encodeURIComponent(id)}/complete`, { transferReference }));
