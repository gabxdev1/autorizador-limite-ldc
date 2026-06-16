package br.com.gabxdev.ultis;

import org.springframework.stereotype.Component;

import java.net.InetAddress;

@Component
public class ObterHostUtils {

    public String obterHost() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String obterIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
