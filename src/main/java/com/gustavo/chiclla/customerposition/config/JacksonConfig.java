package com.gustavo.chiclla.customerposition.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Configures Jackson to serialize all BigDecimal values with exactly 3 decimal places.
 * Example: 45000 → 45000.000  |  42.5 → 42.500  |  887477.8448 → 887477.845
 *
 * Applied globally — no annotation required on fields.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public SimpleModule bigDecimalSerializerModule() {
        var module = new SimpleModule("BigDecimal3DecimalsModule");
        module.addSerializer(BigDecimal.class, new BigDecimal3Serializer());
        return module;
    }

    static class BigDecimal3Serializer extends JsonSerializer<BigDecimal> {

        @Override
        public void serialize(BigDecimal value, JsonGenerator gen, SerializerProvider provider)
                throws IOException {
            if (value == null) {
                gen.writeNull();
                return;
            }
            // toPlainString() avoids scientific notation (e.g. 1E+5 → 100000.000)
            gen.writeNumber(value.setScale(3, RoundingMode.HALF_UP).toPlainString());
        }
    }
}
