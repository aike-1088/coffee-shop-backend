package edu.cafuc.service;

import edu.cafuc.model.Coffee;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CoffeeService {
    private final Map<String, Coffee> coffeeMenu = new ConcurrentHashMap<>();

      // 项目启动时初始化菜单
      @PostConstruct
      /*
      * @Data注解只生成了无参构造，所以要改为使用无参构造函数创建对象，然后通过set方法设置属性*/
      public void initMenu() {
          Coffee latte = new Coffee();
          latte.setName("拿铁");
          latte.setPrice(28.0);
          coffeeMenu.put("拿铁", latte);

          Coffee americano = new Coffee();
          americano.setName("美式");
          americano.setPrice(24.0);
          coffeeMenu.put("美式", americano);

          Coffee mocha = new Coffee();
          mocha.setName("摩卡");
          mocha.setPrice(26.0);
          coffeeMenu.put("摩卡", mocha);

          Coffee cappuccino = new Coffee();
          cappuccino.setName("卡布奇诺");
          cappuccino.setPrice(22.0);
          coffeeMenu.put("卡布奇诺", cappuccino);

          Coffee caramelMacchiato = new Coffee();
          caramelMacchiato.setName("焦糖玛奇朵");
          caramelMacchiato.setPrice(32.0);
          coffeeMenu.put("焦糖玛奇朵", caramelMacchiato);

          Coffee flatWhite = new Coffee();
          flatWhite.setName("澳白");
          flatWhite.setPrice(30.0);
          coffeeMenu.put("澳白", flatWhite);
      }


    public List<Coffee> getAllCoffee() {
        return new ArrayList<>(coffeeMenu.values());
    }

    public Optional<Coffee> findCoffeeByName(String name) {
        return Optional.ofNullable(coffeeMenu.get(name));
    }

    // 管理端：添加新咖啡
    public Coffee addCoffee(String name, Double price) {
        if (coffeeMenu.containsKey(name)) {
            throw new RuntimeException("咖啡[" + name + "]已存在");
        }
        Coffee coffee = new Coffee();
        coffee.setName(name);
        coffee.setPrice(price);
        coffeeMenu.put(name, coffee);
        return coffee;
    }

    // 管理端：删除咖啡
    public void removeCoffee(String name) {
        if (!coffeeMenu.containsKey(name)) {
            throw new RuntimeException("咖啡[" + name + "]不存在");
        }
        coffeeMenu.remove(name);
    }

    // 管理端：更新价格
    public Coffee updatePrice(String name, Double newPrice) {
        Coffee coffee = coffeeMenu.get(name);
        if (coffee == null) {
            throw new RuntimeException("咖啡[" + name + "]不存在");
        }
        coffee.setPrice(newPrice);
        return coffee;
    }
}