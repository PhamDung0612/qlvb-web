package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ChungThuSoTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static ChungThuSo getChungThuSoSample1() {
        return new ChungThuSo()
            .id(1L)
            .soSerial("soSerial1")
            .chuThe("chuThe1")
            .toChucCap("toChucCap1")
            .duongDanTep("duongDanTep1")
            .matKhauTep("matKhauTep1");
    }

    public static ChungThuSo getChungThuSoSample2() {
        return new ChungThuSo()
            .id(2L)
            .soSerial("soSerial2")
            .chuThe("chuThe2")
            .toChucCap("toChucCap2")
            .duongDanTep("duongDanTep2")
            .matKhauTep("matKhauTep2");
    }

    public static ChungThuSo getChungThuSoRandomSampleGenerator() {
        return new ChungThuSo()
            .id(longCount.incrementAndGet())
            .soSerial(UUID.randomUUID().toString())
            .chuThe(UUID.randomUUID().toString())
            .toChucCap(UUID.randomUUID().toString())
            .duongDanTep(UUID.randomUUID().toString())
            .matKhauTep(UUID.randomUUID().toString());
    }
}
