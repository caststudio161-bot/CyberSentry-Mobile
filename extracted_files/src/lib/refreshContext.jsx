import React, { createContext, useContext, useRef, useCallback, useMemo } from "react";

const RefreshContext = createContext(null);

export function RefreshProvider({ children }) {
  const handlerRef = useRef(null);
  const setRefreshHandler = useCallback((fn) => { handlerRef.current = fn; }, []);
  const getRefreshHandler = useCallback(() => handlerRef.current, []);
  const value = useMemo(() => ({ setRefreshHandler, getRefreshHandler }), [setRefreshHandler, getRefreshHandler]);
  return <RefreshContext.Provider value={value}>{children}</RefreshContext.Provider>;
}

export function useRefresh() {
  return useContext(RefreshContext);
}