package com.perfulandia.ms_inventario;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MsInventarioApplicationTests {

    @Test
    void contextLoads() {
    }

    // SE AGREGA PARA EL 100%
    @Test
    void mainEjecutaAplicacion() {
        MsInventarioApplication.main(new String[] {});
    }
}