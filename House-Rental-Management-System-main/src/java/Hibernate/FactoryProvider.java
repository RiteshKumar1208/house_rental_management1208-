/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Hibernate;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * @author Rohit
 */
public class FactoryProvider {
    static SessionFactory factory = null;

    public static SessionFactory getFactory() {
        if (factory == null) {
            try {
                factory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
            } catch (Exception e) {
                // The old code swallowed the exception and returned null,
                // causing hard-to-diagnose NullPointerExceptions in every
                // DAO call. Fail fast with the real cause instead.
                throw new IllegalStateException("Could not build Hibernate SessionFactory", e);
            }
        }
        return factory;
    }
}
