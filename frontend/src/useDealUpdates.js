import { useEffect, useRef } from 'react';
import { Client } from '@stomp/stompjs';

/**
 * Subscribes to the backend's STOMP topic and calls `onUpdate` whenever deals change.
 * Also calls it on every (re)connect so nothing is missed while the socket was down.
 */
export function useDealUpdates(onUpdate) {
  const callback = useRef(onUpdate);

  useEffect(() => {
    callback.current = onUpdate;
  });

  useEffect(() => {
    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws';
    const client = new Client({
      brokerURL: `${protocol}://${window.location.host}/realtime`,
      reconnectDelay: 5000,
      onConnect: () => {
        callback.current();
        client.subscribe('/topic/deals', () => callback.current());
      },
    });
    client.activate();
    return () => client.deactivate();
  }, []);
}
