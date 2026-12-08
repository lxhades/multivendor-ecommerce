import { normalizeShopPage } from "./shopPage.js";
import axiosClient from "../axiosClient.js";

export async function getAdminShops(params, options) {
  const { data } = await axiosClient.get("/api/shops/admin", { ...options, params });
  return normalizeShopPage(data.data);
}

export async function getAdminShop(shopId, options) {
  const { data } = await axiosClient.get(`/api/shops/admin/${encodeURIComponent(shopId)}`, options);
  return data.data;
}

export async function updateAdminShopStatus(shopId, shopStatus, reason, options) {
  const { data } = await axiosClient.patch(`/api/shops/admin/${encodeURIComponent(shopId)}/status`, undefined, { ...options, params: { shopStatus, ...(reason && { reason }) } });
  return data.data;
}

export async function closeAdminShop(shopId, options) {
  await axiosClient.delete(`/api/shops/admin/${encodeURIComponent(shopId)}`, options);
}

export async function getPendingShops(params, options) {
  const { data } = await axiosClient.get("/api/shops/admin/pending", { ...options, params });
  return normalizeShopPage(data.data);
}

export async function approveShop(shopId, reason, options) {
  const { data } = await axiosClient.post(`/api/shops/admin/${encodeURIComponent(shopId)}/approve`, { reason }, options);
  return data.data;
}

export async function rejectShop(shopId, reason, options) {
  const { data } = await axiosClient.post(`/api/shops/admin/${encodeURIComponent(shopId)}/reject`, { reason }, options);
  return data.data;
}
