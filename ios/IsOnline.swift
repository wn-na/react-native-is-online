import React

@objc(IsOnline)
class IsOnline: RCTEventEmitter {
    
    var timer: Timer?

    override func supportedEvents() -> [String]! {
        return ["reportEvent"]
    }

    private func log(message: String) {
        print("[react-native-is-online] \(message)")
    }
    
    @objc
    func start(_ url: String, timer: NSNumber) {
        stop()
        let interval = Double(truncating: timer)
        let safeInterval = interval.isNaN || interval <= 0 ? 60.0 : interval
        
        log(message: "start, url: \(url), timer: \(timer), safeInterval: \(safeInterval)")
        DispatchQueue.main.async {
            self.checkStatus(url) { result in
                self.sendEvent(withName: "reportEvent", body: result)
            }
            self.timer = Timer
                .scheduledTimer(withTimeInterval: safeInterval, repeats: true) { [weak self] _ in
                    guard let self = self else { return }
                    self.checkStatus(url) { result in
                        self.sendEvent(withName: "reportEvent", body: result)
                    }
                }
            RunLoop.main
                .add(self.timer!, forMode: .common)
        }
    }

    @objc
    func stop() {
        log(message: "stop")
        timer?.invalidate()
        timer = nil
    }

    @objc
    func getReport(
        _ url: String,
        resolver: @escaping RCTPromiseResolveBlock,
        rejecter: @escaping RCTPromiseRejectBlock
    ) {
        self.checkStatus(url) { result in
            self.log(message: "getReport. url: \(url), result: \(result)")
            resolver(result)
        }
    }

    private func dnsCheck(_ host: String) -> Bool {
        var hints = addrinfo(
            ai_flags: 0,
            ai_family: AF_UNSPEC,
            ai_socktype: 0,
            ai_protocol: 0,
            ai_addrlen: 0,
            ai_canonname: nil,
            ai_addr: nil,
            ai_next: nil
        )
        var result: UnsafeMutablePointer<addrinfo>?
        let status = getaddrinfo(host, nil, &hints, &result)
        log(message: "dnsCheck success. host: \(host)")
        if status == 0 {
            freeaddrinfo(result)
            return true
        }
        log(
            message: "dnsCheck failed. host: \(host), Error: \(gai_strerror(status))"
        )
        return false
    }

    private func checkStatus(
        _ urlString: String,
        completionHandler: @escaping ([String: Any]?) -> Void
    ) {
        guard let url = URL(string: urlString) else { return }
        let host = url.host ?? ""
        let checkDNS = self.dnsCheck(host)
        
        let task = URLSession.shared.dataTask(with: url) { _, response, error in
            var result: [String: Any] = ["checkDNS": checkDNS]
            result["connected"] = false
            if let http = response as? HTTPURLResponse {
                let statusCode = http.statusCode
                result["statusCode"] = statusCode
                if statusCode >= 200 && statusCode < 400 {
                    result["connected"] = true
                }
            }
            
            if let error = error {
                result["errorCode"] = (error as NSError).code
                result["error"] = error.localizedDescription
                result["errorName"] = (error as NSError).domain
            }
            
            self.log(message: "checkStatus. url: \(url), result: \(result)")
            completionHandler(result)
        }
        task.resume()
    }
}
