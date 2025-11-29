import type { NativeEventEmitter } from 'react-native';

export type Report = {
  checkDNS: boolean;
  connected: boolean;
  statusCode: number;
  /** iOS only */
  errorCode?: number;
  error?: string;
  errorName?: string;
};

export type ReportCallback = (report: Report) => void;

export interface NativeIsOnlineModule {
  start: (url: string, timer: number) => void;
  stop: () => void;
  getReport: (url: string) => Promise<Report>;
}

export type NativeIsOnlineEventEmitter = Omit<
  NativeEventEmitter,
  'addListener' | 'removeAllListeners'
> & {
  addListener: (
    eventType: 'reportEvent',
    listener: ReportCallback
  ) => ReturnType<NativeEventEmitter['addListener']>;
  removeAllListeners: (eventType: 'reportEvent') => void;
};
