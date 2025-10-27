package com.bip.config;

import com.bip.ejb.BeneficioEjbService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import java.util.Properties;

@Slf4j
@Configuration
public class EjbConfig {

    @Value("${ejb.remote.provider-url}")
    private String providerUrl;

    @Value("${ejb.remote.app-name}")
    private String appName;

    @Value("${ejb.remote.module-name}")
    private String moduleName;

    @Value("${ejb.remote.distinct-name}")
    private String distinctName;

    @Bean
    public BeneficioEjbService beneficioEjbService() throws NamingException {
        log.info("Configurando conexão remota EJB...");
        
        Properties properties = new Properties();
        properties.put(Context.INITIAL_CONTEXT_FACTORY, 
            "org.wildfly.naming.client.WildFlyInitialContextFactory");
        properties.put(Context.PROVIDER_URL, providerUrl);
        properties.put("jboss.naming.client.ejb.context", "true");
        
        InitialContext context = new InitialContext(properties);
        
        String jndiName = String.format(
            "ejb:%s/%s/%s/%s!%s",
            appName,
            moduleName,
            distinctName.isEmpty() ? "" : distinctName,
            "BeneficioEjbService",
            BeneficioEjbService.class.getName()
        );
        
        log.info("JNDI Lookup: {}", jndiName);
        
        BeneficioEjbService ejbService = (BeneficioEjbService) context.lookup(jndiName);
        
        log.info("✅ Conexão EJB estabelecida com sucesso!");
        
        return ejbService;
    }
}
