package br.com.gabxdev.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class HttpClientConfig {

    @Bean(destroyMethod = "close")
    ExecutorService httpClientWriteVt() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    @Bean(destroyMethod = "close")
    ExecutorService httpClientCompletionPool() {
        return Executors.newFixedThreadPool(8);
    }

    @Bean
    public HttpClient jdkHttpClient(ExecutorService httpClientCompletionPool) {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(500))
                .executor(httpClientCompletionPool)
                .followRedirects(HttpClient.Redirect.NEVER)
                .version(HttpClient.Version.HTTP_2)
                .build();
    }

    @Bean
    public ClientHttpRequestFactory requestFactory(HttpClient jdkHttpClient, ExecutorService httpClientWriteVt) {
        JdkClientHttpRequestFactory jdkClientHttpRequestFactory = new JdkClientHttpRequestFactory(jdkHttpClient, httpClientWriteVt);

        jdkClientHttpRequestFactory.setReadTimeout(500);

        return jdkClientHttpRequestFactory;
    }

    @Bean
    public RestClient callbackClient(
            ClientHttpRequestFactory requestFactory
    ) {
        return RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }
}
