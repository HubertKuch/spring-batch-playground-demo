package pl.hubertkuch.batchintegrationdemo.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;

@RestController
public class InfoController {

    @GetMapping("/info")
    public String info() throws UnknownHostException {
        var localhost = InetAddress.getLocalHost();
        return "Instance ID: " + localhost.getHostName() + " (" + localhost.getHostAddress() + ")";
    }
}
