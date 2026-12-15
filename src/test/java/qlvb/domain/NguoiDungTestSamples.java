package qlvb.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class NguoiDungTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static NguoiDung getNguoiDungSample1() {
        return new NguoiDung().id(1L).hoTen("hoTen1").soDienThoai("soDienThoai1");
    }

    public static NguoiDung getNguoiDungSample2() {
        return new NguoiDung().id(2L).hoTen("hoTen2").soDienThoai("soDienThoai2");
    }

    public static NguoiDung getNguoiDungRandomSampleGenerator() {
        return new NguoiDung()
            .id(longCount.incrementAndGet())
            .hoTen(UUID.randomUUID().toString())
            .soDienThoai(UUID.randomUUID().toString());
    }
}
