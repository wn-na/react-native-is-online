import { NativeEventEmitter, NativeModules, Platform } from 'react-native';
import type {
  NativeIsOnlineEventEmitter,
  ReportCallback,
  Report,
  NativeIsOnlineModule,
} from './type';

// @ts-expect-error
const isTurboModuleEnabled = global.__turboModuleProxy != null;

const IsOnlineNativeModule = (
  isTurboModuleEnabled
    ? require('./spec/NativeIsOnline').default
    : NativeModules?.IsOnline
) as NativeIsOnlineModule;

const IsOnlineNativeModuleEmitter =
  Platform.OS === 'ios' || Platform.OS === 'android'
    ? (new NativeEventEmitter(
        IsOnlineNativeModule as any
      ) as NativeIsOnlineEventEmitter)
    : undefined;

/**
 * Receive periodic reports via callback for a specific URL.
 *
 * The interval is in seconds.
 */
const start = (url: string, interval = 60, callback?: ReportCallback) => {
  IsOnlineNativeModule.start(url, interval ?? 60);
  if (callback) {
    IsOnlineNativeModuleEmitter?.addListener('reportEvent', callback);
  }
};

/**
 * Stop Receive periodic reports
 */
const stop = () => {
  IsOnlineNativeModule.stop();
};

const addEventListener = (callback: ReportCallback) => {
  IsOnlineNativeModuleEmitter?.addListener('reportEvent', callback);
};

/** remove All Event */
const removeEventListener = () => {
  IsOnlineNativeModuleEmitter?.removeAllListeners('reportEvent');
};

/** Receive a network report for a specific URL */
const getReport = async (url: string) => {
  return IsOnlineNativeModule?.getReport(url);
};

const IsOnline = {
  start,
  stop,
  addEventListener,
  removeEventListener,
  getReport,
};

export { IsOnline, type Report };
