package com.re.ss14b3;

import jakarta.transaction.Transaction;
import jakarta.websocket.Session;

public class ProductService {
    public void placeOrderFlashSale(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.get(Product.class, productId, LockMode.PESSIMISTIC_WRITE);

            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }

            if (product.getStock() < quantity) {
                throw new Exception("Xin lỗi, sản phẩm đã hết hàng!");
            }

            product.setStock(product.getStock() - quantity);
            session.merge(product);

            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("SUCCESS");
            session.persist(order);

            tx.commit();
            System.out.println("Chúc mừng! Bạn đã săn được iPhone 15.");

        } catch (org.hibernate.PessimisticLockException e) {
            if (tx != null) tx.rollback();
            System.out.println("Hệ thống đang bận do lượng truy cập lớn, vui lòng thử lại sau!");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
