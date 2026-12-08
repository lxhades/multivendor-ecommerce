import axiosClient from "../axiosClient.js";

const base = "/api/settlements/admin";
const item = (id) => `${base}/${encodeURIComponent(id)}`;
const unwrap = async (request) => (await request).data.data;

export const getAdminSettlements = (params, options) => unwrap(axiosClient.get(base, { ...options, params }));
export const getSettlementSummary = (period, options) => unwrap(axiosClient.get(`${base}/summary`, { ...options, params: { period } }));
export const getAdminSettlementItems = (id, params, options) => unwrap(axiosClient.get(`${item(id)}/items`, { ...options, params }));
export const generateSettlements = (period) => unwrap(axiosClient.post(`${base}/generate`, undefined, { params: { period } }));
export const approveSettlement = (id) => unwrap(axiosClient.post(`${item(id)}/approve`));
export const holdSettlement = (id, reason) => unwrap(axiosClient.post(`${item(id)}/hold`, { reason }));
export const releaseSettlement = (id) => unwrap(axiosClient.post(`${item(id)}/release`));
export const markSettlementPaid = (id, transferReference) => unwrap(axiosClient.post(`${item(id)}/mark-paid`, { transferReference }));
export const getCommissionRate = (options) => unwrap(axiosClient.get(`${base}/commission-rate`, options));
export const updateCommissionRate = (commissionBps) => unwrap(axiosClient.put(`${base}/commission-rate`, { commissionBps }));
