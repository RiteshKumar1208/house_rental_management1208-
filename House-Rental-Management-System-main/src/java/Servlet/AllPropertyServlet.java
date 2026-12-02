/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Servlet;

import HelperClasses.EntityHelper;
import HelperClasses.Helper;
import entities.House;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 *
 * @author Admin
 */
public class AllPropertyServlet extends HttpServlet {

    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession();
        PrintWriter out = res.getWriter();
        String data = "";
        String formType = req.getParameter("Allproperty");


        if (req.getParameter("shouse") != null) {
            String key = req.getParameter("shouse");
            if (key != null && !key.isEmpty() && !key.equalsIgnoreCase("all")) {
                session.setAttribute("sHouse", key);
            } else {
                session.removeAttribute("sHouse");
            }

            String type = req.getParameter("type");
            if (type != null && !type.isEmpty() && !type.equalsIgnoreCase("all")) {
                session.setAttribute("sType", type);
            } else {
                session.removeAttribute("sType");
            }

            String city = req.getParameter("city");
            if (city != null && !city.isEmpty() && !city.equalsIgnoreCase("all")) {
                session.setAttribute("sCity", city);
            } else {
                session.removeAttribute("sCity");
            }

            String bed = req.getParameter("bed");
            if (bed != null && !bed.isEmpty() && !bed.equalsIgnoreCase("all")) {
                System.out.println("bed room session created");
                session.setAttribute("sBed", bed);
            } else {
                System.out.println("bed room session destroyed");
                session.removeAttribute("sBed");
            }

            String garage = req.getParameter("garage");
            if (garage != null && !garage.isEmpty() && !garage.equalsIgnoreCase("all")) {
                System.out.println("garage room session created");
                session.setAttribute("sGarage", garage);
            } else {
                System.out.println("garage room session destroyed");
                session.removeAttribute("sGarage");
            }

            String bath = req.getParameter("bath");
            if (bath != null && !bath.isEmpty() && !bath.equalsIgnoreCase("all")) {
                System.out.println("bath room session created");
                session.setAttribute("sBath", bath);
            } else {
                System.out.println("bath room session destroyed");
                session.removeAttribute("sBath");
            }

            String price = req.getParameter("price");
            if (price != null && !price.isEmpty() && !price.equalsIgnoreCase("all")) {
                session.setAttribute("sPrice", price);
            } else {
                session.removeAttribute("sPrice");
            }

            res.sendRedirect("AllProperty.jsp");
            return;
        } else


      {

        if (formType != null) {
            String pageNoParam = req.getParameter("pageNo");
            if (pageNoParam == null) {
                out.print(data);
                return;
            }
            int pageNo;
            try {
                pageNo = Integer.parseInt(pageNoParam);
            } catch (NumberFormatException e) {
                pageNo = 1;
            }
            if (pageNo < 1) {
                pageNo = 1;
            }
            String searchKey = req.getParameter("key");
            if (searchKey == null) {
                searchKey = "";
            }
            int limit = 6;

            // Base query: only houses without a tenant.
            // "Tenants_id=NULL" is never true in SQL/HQL - use "is null".
            StringBuilder queryBuilder = new StringBuilder("from House where tenants is null");
            List<Object> params = new ArrayList<Object>();
            boolean newToOld = false;

            if (searchKey.equalsIgnoreCase("Rent")) {
                queryBuilder.append(" and rentType=?");
                params.add("rent");
            } else if (searchKey.equalsIgnoreCase("Sale")) {
                queryBuilder.append(" and rentType=?");
                params.add("sale");
            } else if (searchKey.equalsIgnoreCase("New to old")) {
                newToOld = true;
            }
            if (session.getAttribute("sHouse") != null) {
                queryBuilder.append(" and name like ?");
                params.add("%" + session.getAttribute("sHouse") + "%");
            }
            if (session.getAttribute("sType") != null) {
                queryBuilder.append(" and rentType=?");
                params.add(session.getAttribute("sType"));
            }
            if (session.getAttribute("sCity") != null) {
                queryBuilder.append(" and district=?");
                params.add(session.getAttribute("sCity"));
            }
            if (session.getAttribute("sBed") != null) {
                queryBuilder.append(" and bedNo=?");
                params.add(session.getAttribute("sBed"));
            }
            if (session.getAttribute("sGarage") != null) {
                queryBuilder.append(" and garageNo=?");
                params.add(session.getAttribute("sGarage"));
            }
            if (session.getAttribute("sBath") != null) {
                queryBuilder.append(" and bathNo=?");
                params.add(session.getAttribute("sBath"));
            }
            if (session.getAttribute("sPrice") != null) {
                try {
                    queryBuilder.append(" and rent<=?");
                    params.add(Integer.parseInt(session.getAttribute("sPrice").toString()));
                } catch (NumberFormatException e) {
                    System.out.println("Invalid price filter ignored : " + session.getAttribute("sPrice"));
                }
            }
            if (newToOld) {
                // The old code reset the query to "from House" here, which
                // dropped the tenant filter and never actually sorted.
                queryBuilder.append(" order by date desc");
            }
            String query = queryBuilder.toString();
            System.out.println("Query is : " + query);

            int offset = (pageNo - 1) * limit;
            List<House> houseList = EntityHelper.getDataForpagination(query, offset, limit, params.toArray());
            if (houseList.size() == 0) {
                data += "<div class=' col-12 text-center text-muted  my-5'><h6 class='merienda'>Sorry no result found !</h6> </div>";
            }
            for (House house : houseList) {
                String photo = "";
                if (house.getPhotos() != null && !house.getPhotos().isEmpty()) {
                    photo = house.getPhotos().get(0).getName();
                }
               data += " <div class=\"mt-5 col-12 col-sm-6 col-md-4\">\n"
                        + "\n"
                        + "                      <div class=' card home-card'>\n"
                        + "                            <div class='card-body m-0 p-0'>\n"
                        + "                                <img class=\" card-img p-0 \" src='files/images/HouseImg/" + Helper.escapeHtml(photo) + "'>\n"
                        + "                                   <div class=\"bg card-img-overlay \">\n"
                        + "                                       <div class=\"home-content \">\n"
                        + "                                             <h3 class=\"home-name text-light \">" + Helper.escapeHtml(house.getName()) + "</h3>\n"
                        + "                                       <div class=\"text-center btn-border\">" + Helper.escapeHtml(house.getRentType()) + " | $" + house.getRent() + "</div>\n"
                        + "                                       <h6 class='mt-3 text-light'><a href=\"singleProperty.jsp?id=" + house.getId() + "\" class=\"a text-light\">View All Detailes</a><i class=\"mx-2 text-light fa fa-angle-right\"></i></h6>\n"
                        + "                                       \n"
                        + "                                       <div class=\"px-2 py-2 img-side bg-success row\" style=\"width:117%\" >\n"

                        + "                                           <div class=\"col-2 m-0 p-0 \">\n"
                        + "                                               <h6>Beds</h6>\n"
                        + "                                               <small class=\"text-light\">" + Helper.escapeHtml(house.getBedNo()) + "</small>\n"
                        + "                                           </div>\n"
                        + "                                           <div class=\"col-3 \">\n"
                        + "                                                <h6>Baths</h6>\n"
                        + "                                               <small class=\"text-light\">" + Helper.escapeHtml(house.getBathNo()) + "</small>\n"
                        + "                                           </div>\n"
                        + "                                           <div class=\"col-4\">\n"
                        + "                                                <h6>Garages</h6>\n"
                        + "                                               <small class=\"text-light\">" + Helper.escapeHtml(house.getGarageNo()) + "</small>\n"
                        + "                                           </div>\n"
                        + "                                           <div class=\" col-3 m-0\">\n"
                        + "                                               <h6> Area</h6>\n"
                        + "                                               <small class=\"text-light\">340sq</small>\n"
                        + "                                           </div>\n"
                        + "                                       </div>\n"
                        + "                                       </div>\n"
                        + "                                   </div>\n"
                        + "                            </div>\n"
                        + "                        </div> \n"
                        + "                     \n"
                        + "                     </div>";

            }//for each lop end
            if (houseList.size() >= limit || offset != 0) {
                data += "<div class='col-12 mt-5'>"
                        + "<ul class='pagination justify-content-end px-4'>";
                // count only the rows matching the current filter instead of
                // loading every house to compute the page count
                String countQuery = "select count(h) " + query.substring("from House".length());
                // an "order by" clause is not valid in an aggregate count query
                int orderByIndex = countQuery.toLowerCase().indexOf(" order by");
                if (orderByIndex >= 0) {
                    countQuery = countQuery.substring(0, orderByIndex);
                }
                int total = EntityHelper.getCount(countQuery, params.toArray());
                int n = total / limit;
                if (pageNo != 1)
                    data += "<li onclick=\" property(pno='" + (pageNo - 1) + "') \" class=\"page-item\"><a class=\"page-link\">&laquo;</a></li>\n";

                for (int i = 1; i <= n + 1; i++) {
                    if (i == pageNo)
                        data += "<li class=\"page-item active \" onclick=\" property(pno='" + i + "') \" ><a class=\"page-link pactive\">" + i + "</a></li>\n";
                    else
                        data += "<li class=\"page-item \" onclick=\" property(pno='" + i + "') \" ><a class=\"page-link\">" + i + "</a></li>\n";
                }
                if (pageNo != n + 1)
                    data += "<li onclick=\" property(pno='" + (pageNo + 1) + "') \" class=\"page-item\"><a class=\"page-link\">&raquo;</a></li>\n";

                data += "</ul>"
                        + "</div>";
            }
        }
      }
        out.println(data);
    }//doPost method end

}//class end
