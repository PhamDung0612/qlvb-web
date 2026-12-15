package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class VanBanTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + 2 * Short.MAX_VALUE);

    public static VanBan getVanBanSample1() {
        return new VanBan()
            .id(1L)
            .trichYeu("trichYeu1")
            .hinhThuc("hinhThuc1")
            .linhVuc("linhVuc1")
            .so(1)
            .soKyHieu("soKyHieu1")
            .lyDoTraLai("lyDoTraLai1")
            .coQuanBanHanh("coQuanBanHanh1");
    }

    public static VanBan getVanBanSample2() {
        return new VanBan()
            .id(2L)
            .trichYeu("trichYeu2")
            .hinhThuc("hinhThuc2")
            .linhVuc("linhVuc2")
            .so(2)
            .soKyHieu("soKyHieu2")
            .lyDoTraLai("lyDoTraLai2")
            .coQuanBanHanh("coQuanBanHanh2");
    }

    public static VanBan getVanBanRandomSampleGenerator() {
        return new VanBan()
            .id(longCount.incrementAndGet())
            .trichYeu(UUID.randomUUID().toString())
            .hinhThuc(UUID.randomUUID().toString())
            .linhVuc(UUID.randomUUID().toString())
            .so(intCount.incrementAndGet())
            .soKyHieu(UUID.randomUUID().toString())
            .lyDoTraLai(UUID.randomUUID().toString())
            .coQuanBanHanh(UUID.randomUUID().toString());
    }
}
