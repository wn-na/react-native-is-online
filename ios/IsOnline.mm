#import <React/RCTBridgeModule.h>
#import <React/RCTEventEmitter.h>

@interface RCT_EXTERN_MODULE(IsOnline, RCTEventEmitter)
RCT_EXTERN__BLOCKING_SYNCHRONOUS_METHOD(start:(NSString) url timer:(NSNumber) timer)
RCT_EXTERN__BLOCKING_SYNCHRONOUS_METHOD(stop)
RCT_EXTERN_METHOD(getReport:(NSString) url resolver:(RCTPromiseResolveBlock) resolve rejecter:(RCTPromiseRejectBlock) reject)
@end
