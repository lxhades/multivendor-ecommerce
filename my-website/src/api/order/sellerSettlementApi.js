import axiosClient from "../axiosClient.js";

const base = (shopId) => `/api/settlements/seller/shops/${encodeURIComponent(shopId)}`;

export async function getSellerSettlements(shopId, params, options) {
  const { data } = await axiosClient.get(base(shopId), { ...options, params });
  return data.data;
}

export async function getSellerSettlementItems(shopId, settlementId, params, options) {
  const { data } = await axiosClient.get(`${base(shopId)}/${encodeURIComponent(settlementId)}/items`, { ...options, params });
  return data.data;
}
