import { TurboModuleRegistry, type TurboModule } from 'react-native';
import type { Report } from '../type';

export interface Spec extends TurboModule {
  start: (url: string, timer: number) => void;
  stop: () => void;
  getReport: (url: string) => Promise<Report>;
}

export default TurboModuleRegistry.getEnforcing<Spec>('IsOnline');
