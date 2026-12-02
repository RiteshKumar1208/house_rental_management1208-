/*
 All Entity relate functions are here
 */
package HelperClasses;

import Hibernate.FactoryProvider;
import entities.HousePhotos;
import java.util.List;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;


public class EntityHelper {

    /**
     * Runs a select query. Use the parameterised overload when the query
     * contains user input to avoid HQL injection.
     */
    public static List getByQuery(String q) {
        Session session = FactoryProvider.getFactory().openSession();
        List resultListData;
        try {
            System.out.println("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
            Query query = session.createQuery(q);
            resultListData = query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        } finally {
            session.close();
        }
        return resultListData;
    }

    /**
     * Runs a parameterised select query. All user supplied values must be
     * passed as parameters, never concatenated into the HQL string.
     */
    public static List getByQuery(String q, Object... params) {
        Session session = FactoryProvider.getFactory().openSession();
        List resultListData;
        try {
            System.out.println("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
            Query query = session.createQuery(q);
            for (int i = 0; i < params.length; i++) {
                query.setParameter(i, params[i]);
            }
            resultListData = query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        } finally {
            session.close();
        }
        return resultListData;
    }

    /**
     * Counts the rows matching the given (parameterised) query.
     * Used for correct pagination totals instead of loading every row.
     */
    public static int getCount(String q, Object... params) {
        Session session = FactoryProvider.getFactory().openSession();
        try {
            Query query = session.createQuery(q);
            for (int i = 0; i < params.length; i++) {
                query.setParameter(i, params[i]);
            }
            Object result = query.uniqueResult();
            return result == null ? 0 : ((Number) result).intValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            session.close();
        }
    }

    public static List getDataForpagination(String q, int start, int end, Object... params) {
        Session session = FactoryProvider.getFactory().openSession();
        List resultListData;
        try {
            Query query = (Query) session.createQuery(q);
            for (int i = 0; i < params.length; i++) {
                query.setParameter(i, params[i]);
            }
            query.setFirstResult(start);
            query.setMaxResults(end);
            resultListData = query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        } finally {
            session.close();
        }
        return resultListData;
    }

    public static boolean updateData(List data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        Session session = FactoryProvider.getFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.update(data.get(0));
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    /**
     * Saves a new entity. The old version always returned false even when
     * the commit succeeded, so callers could never tell success from
     * failure.
     */
    public static boolean saveNewData(List data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        System.out.println("Save data : " + data);
        Session session = FactoryProvider.getFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.save(data.get(0));
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    /**
     * Saves a list of house photos. The old version always returned true,
     * even when the insertion failed.
     */
    public static boolean saveNewPhotos(List<HousePhotos> data) {
        System.out.println("Save house photos : " + data);
        if (data == null || data.isEmpty()) {
            return false;
        }
        Session session = FactoryProvider.getFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            for (HousePhotos photo : data) {
                session.save(photo);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            System.out.println("Data insertion error : " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }

    public static boolean deleteData(List data) {
        if (data == null || data.isEmpty()) {
            return false;
        }
        Session session = FactoryProvider.getFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.delete(data.get(0));
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            session.close();
        }
    }
}
