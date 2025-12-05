package main.test;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
    ProductStockTest.class
})
public class ProductStockTestSuite {
    // Suite لتشغيل جميع الاختبارات دفعة واحدة
}
