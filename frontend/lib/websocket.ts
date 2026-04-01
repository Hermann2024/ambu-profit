"use client";

import { useEffect, useState } from "react";

interface WebSocketMessage {
  type: "update" | "alert" | "error";
  data: any;
}

export function useWebSocket(url: string) {
  const [data, setData] = useState<any>(null);
  const [connected, setConnected] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // In production, use real WebSocket
    // const ws = new WebSocket(url);
    // For now, mock with polling
    const timer = setInterval(() => {
      setData({
        profit: Math.floor(Math.random() * 5000),
        trips: Math.floor(Math.random() * 50),
        margin: (Math.random() * 30 + 10).toFixed(1),
      });
      setConnected(true);
    }, 5000);

    return () => clearInterval(timer);
  }, [url]);

  return { data, connected, error };
}