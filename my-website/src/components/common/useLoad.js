import { useEffect, useState } from "react";
import { authErrorMessage } from "../auth/authHelpers.js";

/**
 * Tải dữ liệu theo `key`: đổi key hoặc gọi reload thì tải lại và hủy request cũ.
 * Trả về { data } | { error } | {} (đang tải).
 */
export function useLoad(key, load, fallbackMessage) {
  const [state, setState] = useState({});
  const [attempt, setAttempt] = useState(0);
  const token = `${key}#${attempt}`;
  useEffect(() => {
    const request = new AbortController();
    load(request.signal).then((data) => { if (!request.signal.aborted) setState({ token, data }); })
      .catch((failure) => { if (!request.signal.aborted) setState({ token, error: authErrorMessage(failure, fallbackMessage) }); });
    return () => request.abort();
    // `load` được tạo lại mỗi lần render; `token` quyết định khi nào tải lại.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [token]);
  const current = state.token === token ? state : {};
  return { data: current.data, error: current.error, loading: state.token !== token, reload: () => setAttempt((value) => value + 1) };
}
