/*
 this servlet manage the HouseData(admin)
 */
package adminServlet;

import HelperClasses.EntityHelper;
import HelperClasses.Helper;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import entities.House;
import entities.HouseOwner;
import entities.HousePhotos;
import entities.Payment;
import entities.Tenants;
import entities.User;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;
import org.json.JSONObject;

@MultipartConfig
public class HouseServlet extends HttpServlet {

    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        // Upload directory resolved from the web application itself.
        // The previous hard-coded "D:\TODO\web\files\images\HouseImg"
        // path only existed on the developer's machine.
        String path = Helper.getWebImagePath(req, "files/images/HouseImg");
        System.out.println("Path ; " + path);
        PrintWriter out = res.getWriter();
        String formType = req.getParameter("house");
        System.out.println("FormType : " + formType);
        HttpSession session = req.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        String data = "";
        int limit = 4, pageNo = 1;

        if (formType == null) {
            return;
        }

        if (formType.equalsIgnoreCase("full")) {
            //property(house) page
            data = " <div class=\"row mt-3\">\n"
                    + "                    <div class=\"col-11 AddProprtyNew col-sm-6\">\n"
                    + "                         <h4 class=\"text-muted pointer \" id=\"addNewProperty\"><b>Add New Property</b></h4>\n"
                    + "                    </div>"
                    + "                     <div class='col-11  hide2 DHT  col-sm-6'><h4 class='text-muted'><b>Our Propertys</b></h4></div>                                "
                    + "                    <div class=\"col-11 col-sm-6\">\n"
                    + "                            <input type='text' class='form-control HouseSearch'  placeholder='Search The Property...'>\n"
                    + "                               <div class='list-group SearchArea my-1'></div> \n"
                    + "                    </div>\n"
                    + "                </div>";
            int offset = 0;
            List<HouseOwner> ownerList;
            if (loginUser == null) {
                out.print("<div class='col-12 text-center text-muted my-5'><h6 class='merienda'>Please login first !</h6></div>");
                return;
            }
            if (req.getParameter("OwnerHouse") != null) {//user related houses
                ownerList = EntityHelper.getByQuery("from HouseOwner where oid=?", loginUser.getId());
            } else if (req.getParameter("searchHouseId") == null) {//all data fetch
                String pageNoParam = req.getParameter("pageNo");
                if (pageNoParam != null) {
                    try {
                        pageNo = Integer.parseInt(pageNoParam);
                    } catch (NumberFormatException e) {
                        pageNo = 1;
                    }
                }
                if (pageNo < 1) {
                    pageNo = 1;
                }
                offset = (pageNo - 1) * limit;
                ownerList = EntityHelper.getDataForpagination("from HouseOwner", offset, limit);
            } else {//only serach data fetct
                String searchIdParam = req.getParameter("searchHouseId");
                if (searchIdParam == null) {
                    ownerList = EntityHelper.getByQuery("from HouseOwner");
                } else {
                    try {
                        ownerList = EntityHelper.getByQuery("from HouseOwner where id=?",
                                Integer.parseInt(searchIdParam));
                    } catch (NumberFormatException e) {
                        ownerList = EntityHelper.getByQuery("from HouseOwner");
                    }
                }
            }
            if (ownerList.size() == 0) {
                data += "<div class='col-12 text-center text-muted my-5 py-3'><h5 class=''>No property added by you!</h5></div>";
                out.println(data);
                return;
            }
            for (HouseOwner owner : ownerList) {
                List<House> houseList = owner.getHouse();
                if (houseList == null) {
                    continue;
                }
                for (House house : houseList) {
                    Tenants tenant = house.getTenants();
                    String photoName = "";
                    if (house.getPhotos() != null && !house.getPhotos().isEmpty()) {
                        photoName = house.getPhotos().get(0).getName();
                    }
                    data += ""
                            + "<div class=\" row my-4\">\n"
                            + "                    <div class=\"col-12\">\n"
                            + "                        \n"
                            + "                        <div class=\"row my-3\">\n"
                            + "                            <div class=\"d-none d-sm-inline col-sm-4  \">\n"
                            + "                                <img class=\"img-fluid px-2 \" src=\"files/images/HouseImg/" + Helper.escapeHtml(photoName) + " \" style=\"max-height:320px ;width:360px; \">\n"
                            + "                            </div>\n"
                            + "                            <div class=\" col-sm-8\">\n"
                            + "                                <h5 class='capitalize'><b>" + Helper.escapeHtml(house.getName()) + "</b></h5>\n"
                            + "                                <p class=\"text-muted pr-md-5 text-justify \">" + Helper.escapeHtml(house.getDiscription()) + "</p>\n"
                            + "                                <div class=\"row my-1\">\n"
                            + "                                    <div class=\"col-5\"><b>House ID:</b></div>\n"
                            + "                                    <div class=\"col-6 quick-data text-muted\">" + house.getId() + "</div>\n"
                            + "                                </div>\n"
                            + "                                <div class=\"row my-1\">\n"
                            + "                                    <div class=\"col-5\"><b>Owner name:</b></div>\n"
                            + "                                    <div class=\"col-6 quick-data text-muted\">" + Helper.escapeHtml(owner.getName()) + "</div>\n"
                            + "                                </div>\n"
                            + "                                <div class=\"row my-1\">\n"
                            + "                                    <div class=\"col-5\"><b>District:</b></div>\n"
                            + "                                    <div class=\"col-6 quick-data text-muted\">" + Helper.escapeHtml(house.getDistrict()) + "</div>\n"
                            + "                                </div>\n"
                            + "                                <div class=\"row my-1\">\n"
                            + "                                    <div class=\"col-5\"><b>Date</b></div>\n"
                            + "                                    <div class=\"col-6 quick-data text-muted\">" + Helper.escapeHtml(house.getDate()) + "</div>\n"
                            + "                                </div>\n";
                    if (tenant != null) {

                        data += "<div class=\"row my-1\">\n"
                                + "                                                                 <div class=\"col-5\"><b>Tenant</b></div>\n"
                                + "                                                                     <div class=\"col-6 quick-data text-muted\">" + Helper.escapeHtml(tenant.getName()) + "</div>\n"
                                + "                                                                 </div>\n";
                        if (tenant.getStates() != null && tenant.getStates().equalsIgnoreCase("Apply")) {
                            data += "<div class=\"row my-1\">\n"
                                    + "                                                                     <div class=\"col-5\"><b></b></div>\n"
                                    + "                                                                     <div class=\"col-6 quick-data text-muted text-danger \">New Tenant</div>\n"
                                    + "                                                                 </div>\n";

                        }
                    }


                    data += "                            </div>\n"
                            + "                        </div>\n"
                            + "                        \n"
                            + " <div class=\"text-center alert-secondary agent-bar  col-12\">\n";

                    if (owner.getOid() == loginUser.getId() || isAdmin(loginUser)) {
                        if (req.getParameter("OwnerHouse") != null) {
                            data += "<span class=\"text-muted mx-3 pointer  \" onclick='HouseEdit(\" + owner.getId() + \",\\\"UP\\\")' >Edit</span>\n";

                        } else {
                            data += "<span class=\"text-muted mx-3 pointer  \" onclick='HouseEdit(\" + owner.getId() + \",\\\"none\\\")' >Edit</span>\n";
                        }
                        data += "<span class=\"text-muted mx-3 pointer  \" onclick='HouseDelete(\" + owner.getId() + \")' >Remove</span>\n";
                        data += "<span class=\"text-muted mx-3 pointer  \" ><a class='a text-muted' href='singleProperty.jsp?id=" + house.getId() + "' >View</a></span>\n";

                    } else {
                        data += "<span class=\"text-muted mx-3 pointer  \" ><a class='a text-muted' href='singleProperty.jsp?id=" + house.getId() + "' >View</a></span>\n";
                    }
                    if (tenant != null) {
                        if (tenant.getStates() != null
                                && (tenant.getStates().equalsIgnoreCase("Apply") || tenant.getStates().equalsIgnoreCase("done"))) {
                            if (req.getParameter("OwnerHouse") != null) {
                                data += "<span class=\"text-muted mx-3 pointer  \" ><a class='a text-muted' id='tenant' data-x='UP' data-owner='" + owner.getOid() + "' data-h='" + tenant.getTid() + "' data-t='" + tenant.getId() + "' >Tenant</a></span>\n";
                            } else {
                                data += "<span class=\"text-muted mx-3 pointer  \" ><a class='a text-muted' id='tenant' data-x='none' data-owner='" + owner.getOid() + "' data-h='" + tenant.getTid() + "' data-t='" + tenant.getId() + "' >Tenant</a></span>\n";
                            }
                        }
                    }
                    data += "</div>\n"
                            + "                       </div>\n"
                            + "                  </div>\n";
                }
            }
            //for pagination
            if (ownerList.size() >= limit || offset != 0) {
                data += "<ul class='pagination justify-content-end px-4'>";
                // count only the rows matching the current view
                int total;
                if (req.getParameter("OwnerHouse") != null) {
                    total = EntityHelper.getCount("select count(o) from HouseOwner o where o.oid=?", loginUser.getId());
                } else if (req.getParameter("searchHouseId") != null) {
                    try {
                        total = EntityHelper.getCount("select count(o) from HouseOwner o where o.id=?",
                                Integer.parseInt(req.getParameter("searchHouseId")));
                    } catch (NumberFormatException e) {
                        total = EntityHelper.getCount("select count(o) from HouseOwner o");
                    }
                } else {
                    total = EntityHelper.getCount("select count(o) from HouseOwner o");
                }
                int n = total / limit;
                System.out.println("as :  " + n);
                if (pageNo != 1) {
                    data += "<li onclick=\" house(housePageNo='" + (pageNo - 1) + "')\" class=\"page-item\"><a class=\"page-link\">&laquo;</a></li>\n";
                }

                for (int i = 1; i <= n + 1; i++) {
                    if (i == pageNo) {
                        data += "<li class=\"page-item active\" onclick=\" house(housePageNo='" + i + "') \" ><a class=\"page-link\">" + i + "</a></li>\n";
                    } else {
                        data += "<li class=\"page-item \" onclick=\" house(housePageNo='" + i + "') \" ><a class=\"page-link\">" + i + "</a></li>\n";
                    }
                }
                if (pageNo != n + 1) {
                    data += "<li onclick=\" house(housePageNo='" + (pageNo + 1) + "')\" class=\"page-item\"><a class=\"page-link\">&raquo;</a></li>\n";
                }

                data += "</ul>";

            }

        } else if (formType.equalsIgnoreCase("payment")) {

            int HousePayment = 2;
            try {
                // Razorpay credentials were hard-coded in the source; read
                // them from system properties / env vars instead:
                //   razorpay.key / razorpay.secret
                String key = Helper.getConfig("razorpay.key", "rzp_test");
                String secret = Helper.getConfig("razorpay.secret", "");
                if (secret.isEmpty()) {
                    data = "error";
                } else {
                    RazorpayClient rz = new RazorpayClient(key, secret);
                    JSONObject ob = new JSONObject();
                    ob.put("amount", HousePayment * 100);
                    ob.put("currency", "INR");
                    ob.put("receipt", "TXN_" + Helper.getRandomeNumber(9999));
                    //create a order
                    Order order = rz.Orders.create(ob);
                    System.out.println(order);
                    data = order.toString();
                }
            } catch (RazorpayException | RuntimeException E) {
                data = "error";
                E.printStackTrace();
            }

        } else if (formType.equalsIgnoreCase("addProperty")) { //property(house) form is here


            if (loginUser == null) {
                out.print("<div class='col-12 text-center text-muted my-5'><h6 class='merienda'>Please login first !</h6></div>");
                return;
            }
            data = " <div class=\"card card-body bordered my-3\">\n"
                    + "                    <h4 class=\"text-muted \"><span class='merienda-bold'>Fill The Home Form</span> <span class=\"text-right close Xbtn \" onclick='house()' >X</span>  </h4>\n"
                    + "                <form  class=\"\" id=\"addNewPropertyForm\" enctype=\"multipart/form-data\">\n"
                    + "                    <div class=\"row my-3\">\n"
                    + "                        <div class=\" col-12 col-sm-7 col-md-8\">\n"
                    + "                         <input type='hidden' name='house' value='propertyDataForm'> "
                    + "                         <input type='hidden' name='houseId' id='houseId' value='" + Helper.getRandomeNumber(999999) + "'> "
                    + "                         <input type='hidden' name='user'  id='userType' value='" + Helper.escapeHtml(loginUser.getType()) + "'> "
                    + "                        <input name='House_name' required type=\"text\" placeholder=\"House Name \" class=\" House_name_id form-control\"/>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-5 col-md-4\">\n"
                    + "                    <select  name='Rent_type' class=\"form-control  \">\n"
                    + "                        <option value='rent'>For Rent</option>\n"
                    + "                        <option value='sale'>For Sale</option>        \n"
                    + "                    </select>\n"
                    + "                        </div>\n"
                    + "                    </div>\n"
                    + "                    \n"
                    + "                    <div class=\"row my-3\">\n"
                    + "                        <div class=\" col-12 col-sm-7 col-md-8\">\n"
                    + "                            \n"
                    + "                            <div class=\"dropdown\">\n"
                    + "                                <button type=\"button\" class=\"form-control text-left \" data-toggle=\"dropdown\">Amenities</button>\n"
                    + "                                <div  class=\"dropdown-menu form-control\">\n"
                    + "                                    <div class=\"row p-3\">\n"
                    + "                                     <input type='hidden' class='ani' name='animetie'>"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Balcony\"><span class=\"px-2\">Balcony</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Outdoor kitchen\"><span class=\"px-2\">Outdoor Kitchen</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Cable TV\"><span class=\"px-2\">Cable TV</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Deck\"><span class=\"px-2\">Deck</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Tennis Courts\"><span class=\"px-2\">Tennis Courts</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Internet\"><span class=\"px-2\">Internet</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Parking\"><span class=\"px-2\">Parking</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Sun Room\"><span class=\"px-2\">Sun Room</span></div>\n"
                    + "                                        <div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Concrete Flooring\"><span class=\"px-2\">Concrete Flooring</span></div>\n"
                    + "                                    </div>\n"
                    + "                                </div>\n"
                    + "                            </div>\n"
                    + "                            \n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-5 col-md-4\">\n"
                    + "                            <input required pattern=\"[0-9]{1,}\"  name='House_price' class=\"form-control \" placeholder=\"Open House Price\">\n"
                    + "                        </div>\n"
                    + "                    </div>\n"
                    + "                    \n"
                    + "                    \n"
                    + "                    <input name='House_pic' type=\"file\" class=\"form-control\" multiple='multiple' />\n"
                    + "                    <textarea name='Property_location' class=\"form-control my-3\" rows=\"2\" required placeholder=\"Enter Detailed Home Address\"></textarea>\n"
                    + "                    \n"
                    + "                    <div class=\"row\">\n"
                    + "                        <div class=\"col-12 col-sm-3\">\n"
                    + "                            <select name='Beds' class=\"form-control\">\n"
                    + "                                <option value='0'>Bedrooms In Home</option>\n"
                    + "                                <option value='1'>1 Beds</option>\n"
                    + "                                <option value='2'>2 Beds</option>\n"
                    + "                                <option value='3'>3 Beds</option>\n"
                    + "                                <option value='>3'>More than 3 Beds</option>\n"
                    + "                            </select>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-3\">\n"
                    + "                            <select name='Bath' class=\"form-control\">\n"
                    + "                                <option value='0'>Bathrooms In Home</option>\n"
                    + "                                <option value='1'>1 Bath</option>\n"
                    + "                                <option value='2'>2 Bath</option>\n"
                    + "                                <option value='3'>3 Bath</option>\n"
                    + "                                <option value='>3'>More than 3 Bath</option>\n"
                    + "                            </select>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-3\">\n"
                    + "                            <select name='Garage' class=\"form-control\">\n"
                    + "                                <option value='0'>Garage In Home</option>\n"
                    + "                                <option value='1'>1 Garage</option>\n"
                    + "                                <option value='2'>2 Garage</option>\n"
                    + "                                <option value='3'>3 Garage</option>\n"
                    + "                                <option value='>3'>More than 3 Garage</option>\n"
                    + "                            </select>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-3\">"
                    + "                                <select name='district' class=\"district form-control\">\n"
                    + "                                <option value='0'>District</option>\n"
                    + "                                <option value='nashik'>Nashik</option>\n"
                    + "                                <option value='pune'>Pune</option>\n"
                    + "                                <option value='goa'>Goa</option>\n"
                    + "                                <option value='delhi'>Delhi</option>\n"
                    + "                                <option value='hedrabad'>Hedrabad</option>\n"
                    + "                            </select>" + "  "
                    + " </div>\n"
                    + "                    </div>\n"
                    + "                    \n"
                    + "                    <textarea required name='Property_discription' rows=\"4\" class=\"form-control my-3\" placeholder=\"Property Discription\"></textarea>\n"
                    + "                    <div class=\"text-right\">\n"
                    + "                        <button type=\"reset\" class=\"btn btn-warning btn-sm\">Reset</button>\n"
                    + "                        <button type=\"submit\"  class=\"btn btn-primary btn-sm\">Submit & Pay</button>\n"
                    + "                    </div>\n"
                    + "                </form>\n"
                    + "               </div>";
        } else if (formType.equalsIgnoreCase("savePaymentInfoToDatabase")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String receipt = req.getParameter("receipt");
            String type = req.getParameter("type");
            //System.out.println("receipt : "+receipt+" house no : "+houseNo+" type : "+type+" amount :"+amountString);
            String houseNoParam = req.getParameter("houseNo");
            String amountParam = req.getParameter("amount");
            if (houseNoParam == null || amountParam == null) {
                out.print(data);
                return;
            }
            try {
                int houseId = Integer.parseInt(houseNoParam);
                float amount = Float.parseFloat(amountParam);
                Payment payment = new Payment(receipt, houseId, type, amount / 100, new Date(), loginUser);
                List<Payment> paymentList = new ArrayList<Payment>();
                paymentList.add(payment);
                EntityHelper.saveNewData(paymentList);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }

        } else if (formType.equalsIgnoreCase("propertyDataForm")) {
            if (loginUser == null) {
                out.print("-1");
                return;
            }
            try {

                // The house id is generated server side - the client sent
                // "houseId" could collide with or overwrite an existing
                // house, so the request value is ignored.
                int Id = Helper.getRandomeNumber(999999);
                String hName = (String) req.getParameter("House_name");
                String rentType = (String) req.getParameter("Rent_type");
                // String oName = (String) req.getParameter("Owner_name");

                String hPrice = (String) req.getParameter("House_price");
                String aminities = (String) req.getParameter("animetie");
                // String agentId = (String) req.getParameter("Agent_id");
                String bedRoom = (String) req.getParameter("Beds");
                String bathRoom = (String) req.getParameter("Bath");
                String garage = (String) req.getParameter("Garage");
                String district = (String) req.getParameter("district");
                String hDiscription = (String) req.getParameter("Property_discription");
                String hLocation = (String) req.getParameter("Property_location");
                if (district == null || district.equals("0")) {
                    out.print("-1");
                    return;
                }
                System.out.println("I am tyr to add the property !!!!!!!!!!!!!!!!!! ");

                File file = new File(path);
                System.out.println("I am tyr to add the property !!!!!!!!!!!!!!!!!! ");

                if (!file.exists()) {
                    file.mkdir();
                }

                Calendar cal = Calendar.getInstance();
                String date = "" + cal.get(Calendar.YEAR) + "-" + (cal.get(Calendar.MONTH) + 1) + "-" + cal.get(Calendar.DATE);
                List<Part> part = (List) req.getParts();

                HouseOwner owner = new HouseOwner();
                owner.setOid(loginUser.getId());
                owner.setName(loginUser.getName());

                List<House> houseList = new ArrayList<House>();
                House house = new House();
                house.setId(Id);
                house.setName(hName.trim());
                house.setAddress(hLocation.trim());
                house.setRentType(rentType.trim());
                house.setRent(Integer.parseInt(hPrice));
                house.setBathNo(bathRoom);
                house.setBedNo(bedRoom);
                house.setGarageNo(garage);
                house.setDistrict(district.trim());
                house.setDiscription(hDiscription.trim());
                house.setAminities(aminities == null ? "" : aminities.trim());
                house.setHouseType("home");
                house.setDate(date);
                house.setHouseOwner(owner);

                //for the saving photo in folder
                List<HousePhotos> photos = new ArrayList<HousePhotos>();

                // Only real file uploads are processed: req.getParts() also
                // contains the plain text form fields, and the old
                // "getSize() > 500" check would treat a long description
                // as an image.
                for (Part p : part) {
                    if (p.getSubmittedFileName() != null && !p.getSubmittedFileName().isEmpty()) {

                        String name = Helper.getUniqueImageName("House");

                        HousePhotos photosObj = new HousePhotos();
                        photosObj.setHouse(house);
                        photosObj.setName(name);
                        photos.add(photosObj);
                        //save photo to folder
                        Helper.saveTheImageToFolder(path + File.separator + name, p);
                    }
                }

                System.out.println("fetch : 2");
                house.setPhotos(photos);
                houseList.add(house);
                owner.setHouse(houseList);
                //  EntityHelper.saveNewData(houseList);
                System.out.println("House : 3");

                List<HouseOwner> oList = new ArrayList<HouseOwner>();

                oList.add(owner);
                System.out.println("saved data : " + oList.toString());
                System.out.println("fetch : 4");
                System.out.println("saved data : " + oList);
                if (EntityHelper.saveNewData(oList)) {
                    data = "0";
                } else {
                    data = "-1";
                }
            } catch (Exception e) {
                System.out.println("!!!!!!!!! Error happen here######### : " + e.getMessage());
                e.printStackTrace();
                data = "-1";
            }

        } else if (formType.equalsIgnoreCase("search")) {
            String key = req.getParameter("searchKey");
            if (key == null) {
                out.print(data);
                return;
            }
            List<House> result = EntityHelper.getByQuery(
                    "from House where name like ? or id=?", "%" + key.trim() + "%", key);
            System.out.println("Query worked");
            if (result.size() != 0) {
                int topFiveSearch = 0;
                for (House house : result) {
                    HouseOwner owner = house.getHouseOwner();
                    if (owner == null) {
                        continue;
                    }
                    data += "<div class='px-lg-5 t list-group-item gray house-search pointer' data-house='" + owner.getId() + "' >" + Helper.escapeHtml(house.getName()) + "</div>";
                    topFiveSearch++;
                    if (topFiveSearch == 5) {
                        break;
                    }
                }
            } else {
                data += "<a class='text-muted px-4 py-2 gray'><b>Sorry !</b>result not found...</a>";
            }
        } else if (formType.equalsIgnoreCase("edit")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String editIdParam = req.getParameter("EditHouseId");
            if (editIdParam == null) {
                out.print(data);
                return;
            }
            int id;
            try {
                id = Integer.parseInt(editIdParam);
            } catch (NumberFormatException e) {
                data = "-1";
                out.print(data);
                return;
            }
            List<HouseOwner> ownerl = EntityHelper.getByQuery("from HouseOwner where id=?", id);
            if (ownerl.isEmpty() || !isOwnerOrAdmin(loginUser, ownerl.get(0))) {
                // only the owner (or an admin) may edit the property
                data = "-1";
                out.print(data);
                return;
            }
            List<House> houses = ownerl.get(0).getHouse();
            if (houses == null || houses.isEmpty()) {
                out.print(data);
                return;
            }
            House house = houses.get(0);
            String array[] = house.getAminities() == null ? new String[0] : house.getAminities().split(",");
            String coverPhotoName = "";
            String coverPhotoId = "";
            if (house.getPhotos() != null && !house.getPhotos().isEmpty()) {
                coverPhotoName = house.getPhotos().get(0).getName();
                coverPhotoId = String.valueOf(house.getPhotos().get(0).getId());
            }
            data += "<div class=\"container mt-3 mb-5\">\n"
                    + "           <form class='EditHouseForm' enctype=\"multipart/form-data\">\n"
                    + "               <div class=\"row\">\n"
                    + "                    <div class=\"col-12 col-md-5 mt-md-4\">\n"
                    + "                <input type='hidden' name='CoverImg' value='" + coverPhotoId + "'>                                     "
                    + "                        <img class=\"img-thumbnail\" src=\"files/images/HouseImg/" + Helper.escapeHtml(coverPhotoName) + "\" alt=\"\" style=\"max-height: 600px;width:auto\">\n"
                    + "                        <input name='image' class=\"ml-2 mt-2\" type=\"file\">\n"
                    + "                    </div>\n"
                    + "                    <div class=\"col-12 col-md-7 my-md-2 my-4\">\n"
                    + "                          <input type='hidden' name='house' value='editHouse' >"
                    + "                          <input type='hidden' name='houseId' value='" + house.getId() + "' >"
                    + "                        <input class=\"form-control my-input\"  name='House_name'  value=\"" + Helper.escapeHtml(house.getName()) + "\"  placeholder=\"Enter the house name\"/>\n"
                    + "                        <input class=\"form-control  mt-3 my-input\" name='Owner_name' value=\"" + Helper.escapeHtml(ownerl.get(0).getName()) + "\"  placeholder=\"House owner name\"/>\n"
                    + "                        <div class=\"row my-3\">\n"
                    + "                            <div class=\"col-12 col-sm-6 \">\n"
                    + "                                <input class=\"my-input  form-control\" name='Area' value=\" area \" placeholder=\"Area Of House\">\n"
                    + "                            </div>\n"
                    + "                            \n"
                    + "                            <div class=\"col-6\">\n"
                    + "                                <input class=\"form-control my-input\" name='House_price' value=\"" + house.getRent() + "\" placeholder=\"House Price\">\n"
                    + "                            </div>\n"
                    + "                        </div>\n"
                    + "                        \n"
                    + "                        <div class=\"dropdown\">\n"
                    + "                                <button type=\"button\" class=\"my-input form-control text-left \" data-toggle=\"dropdown\">Amenities</button>\n"
                    + "                                <div  class=\"dropdown-menu form-control\">\n"
                    + "                                    <div class=\"row p-3\">\n"
                    + "                                       <input type='hidden' class='ani2' name='animetie'>";
            boolean flag = false;
            flag = Arrays.asList(array).contains("Balcony");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Balcony\"><span class=\"px-2\">Balcony</span></div>\n";
            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Balcony\"><span class=\"px-2\">Balcony</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Outdoor kitchen");
            if (flag) {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Outdoor kitchen\"><span class=\"px-2\">Out Kitchen</span></div>\n";

            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Outdoor kitchen\"><span class=\"px-2\">Outdoor Kitchen</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Cable TV");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Cable TV\"><span class=\"px-2\">Cable TV</span></div>\n";

            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Cable TV\"><span class=\"px-2\">Cable TV</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Deck");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Deck\"><span class=\"px-2\">Deck</span></div>\n";

            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Deck\"><span class=\"px-2\">Deck</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Tennis Courts");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Tennis Courts\"><span class=\"px-2\">Tennis Courts</span></div>\n";
            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Tennis Courts\"><span class=\"px-2\">Tennis Courts</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Internet");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Internet\"><span class=\"px-2\">Internet</span></div>\n";
            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Internet\"><span class=\"px-2\">Internet</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Parking");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Parking\"><span class=\"px-2\">Parking</span></div>\n";
            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Parking\"><span class=\"px-2\">Parking</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Sun Room");
            if (flag) {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Sun Room\"><span class=\"px-2\">Sun Room</span></div>\n";
            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Sun Room\"><span class=\"px-2\">Sun Room</span></div>\n";
            }
            flag = Arrays.asList(array).contains("Concrete Flooring");
            if (flag) {
                data += "<div  class=\"col-6 col-md-4\"> <input type=\"checkbox\"  checked  class=\"animeties\" value=\"Concrete Flooring\"><span class=\"px-2\">C. Flooring</span></div>\n";
            } else {
                data += "<div class=\"col-6 col-md-4\"> <input type=\"checkbox\" class=\"animeties\" value=\"Concrete Flooring\"><span class=\"px-2\">C. Flooring</span></div>\n";
            }

            data += "</div>\n"
                    + "                                </div>\n"
                    + "                        </div>\n"
                    + "                        \n"
                    + "                        <div class=\"row\">\n"
                    + "                       \n"
                    + "                        <div class=\"col-12 col-sm-6 mt-3\">\n"
                    + "                            <input type=\"button\" class=\"form-control my-input editHousePhotos\" value=\"Photos\">\n"
                    + "                        </div>\n"
                    + "                      <div class=\"col-6 mt-3\">\n"
                    + "                                <select name='Rent_type' class=\"form-control my-input \">                      \n"
                    + "                                    <option value='" + Helper.escapeHtml(house.getRentType()) + "'>" + Helper.escapeHtml(house.getRentType()) + "</option>\n"
                    + "                                    <option value='rent'>For Rent</option>\n"
                    + "                                    <option value='sale'>For Sale</option> \n"
                    + "                                </select>\n"
                    + "                            </div>\n"
                    + "                        <div class=\"col-12 col-sm-6 mt-3\">\n"
                    + "                            <select name='Beds' class=\"form-control my-input\">\n"
                    + "                                <option value='" + Helper.escapeHtml(house.getBedNo()) + "'>" + Helper.escapeHtml(house.getBedNo()) + " Beds</option>\n"
                    + "                                <option value='1'>1 Beds</option>\n"
                    + "                                <option value='2'>2 Beds</option>\n"
                    + "                                <option value='3'>3 Beds</option>\n"
                    + "                                <option value='>3'>More than 3 Beds</option>\n"
                    + "                            </select>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-6 mt-3\">\n"
                    + "                            <select name='Bath' class=\"form-control my-input\">\n"
                    + "                                <option value='" + Helper.escapeHtml(house.getBathNo()) + "'>" + Helper.escapeHtml(house.getBathNo()) + " Bath</option>\n"
                    + "                                <option value='1'>1 Bath</option>\n"
                    + "                                <option value='2'>2 Bath</option>\n"
                    + "                                <option value='3'>3 Bath</option>\n"
                    + "                                <option value='>3'>More than 3 Bath</option>\n"
                    + "                            </select>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-6 mt-3\" >\n"
                    + "                            <select name='Garage' class=\"form-control my-input\">\n"
                    + "                                <option value='" + Helper.escapeHtml(house.getGarageNo()) + "'>" + Helper.escapeHtml(house.getGarageNo()) + " Garage</option>\n"
                    + "                                <option value='1'>1 Garage</option>\n"
                    + "                                <option value='2'>2 Garage</option>\n"
                    + "                                <option value='3'>3 Garage</option>\n"
                    + "                                <option value='>3'>More than 3 Garage</option>\n"
                    + "                            </select>\n"
                    + "                        </div>\n"
                    + "                        <div class=\"col-12 col-sm-6 mt-3\">\n"
                    + "                                <select name='district' class=\"district form-control my-input\">\n"
                    + "                                <option value='" + Helper.escapeHtml(house.getDistrict()) + "'>" + Helper.escapeHtml(house.getDistrict()) + "</option>\n"
                    + "                                <option value='nashik'>Nashik</option>\n"
                    + "                                <option value='pune'>Pune</option>\n"
                    + "                                <option value='goa'>Goa</option>\n"
                    + "                                <option value='delhi'>Delhi</option>\n"
                    + "                                <option value='hedrabad'>Hedrabad</option>\n"
                    + "                            </select>\n"
                    + "                       </div>\n"
                    + "                    </div>\n"
                    + "                        \n"
                    + "                    <textarea name='Property_location' class=\"form-control my-3 my-input\" rows=\"3\" required placeholder=\"Enter Detailed Home Address\">" + Helper.escapeHtml(house.getAddress()) + "</textarea>\n"
                    + "                        \n"
                    + "                    </div>\n"
                    + "                   <div class=\"col-12 mt-0\">\n"
                    + "                    <textarea required name='Property_discription' rows=\"4\" class=\" form-control my-3\" placeholder=\"Property Discription\">" + Helper.escapeHtml(house.getDiscription()) + "</textarea>\n"
                    + "                   </div>\n"
                    + "                </div>\n"
                    + "               <div class=\"text-right\">\n"
                    + "                        <button type=\"reset\" class=\"btn btn-warning btn-sm\">Reset</button>\n"
                    + "                        <button type=\"submit\"  class=\"btn btn-primary btn-sm\">Save</button>\n"
                    + "                    </div>\n"
                    + "           </form>\n"
                    + "       </div>\n"
                    + "       <div class=\"editPhotos p-md-3 p-1\">\n"
                    + "           <h5><span class='text-muted merienda-bold'>Property Photos</span><span class=\"close editHousePhotos \">X</span></h5>\n"
                    + "           <div class=\"row my-4\">\n";
            int n = 1;
            if (house.getPhotos() != null) {
                for (HousePhotos photo : house.getPhotos()) {
                    if (n != 1) {
                        data += "<div class=\" img-body col-12 col-sm-6 mt-2\">\n"
                                + "                   <img class=\" card-img img-fluid\" src=\"files/images/HouseImg/" + Helper.escapeHtml(photo.getName()) + "\">\n"
                                + "                   <div class=\"card-img-overlay\">\n"
                                + "                       <div class=\" " + n + " paction bg-success\">\n"
                                + "                           <span class=\"px-2\" onclick=\"changePhoto('" + photo.getId() + "')\"><i class='fa fa-recycle text-light'></i></span>\n"
                                + "                            <span class=\"px-2 DeleteSinglePhoto \" data-id='" + photo.getId() + "'  ><i class='fa fa-trash text-light'></i></span>\n"
                                + "                       </div>\n"
                                + "                   </div>\n"
                                + "                 \n"
                                + "               </div>\n";
                    }
                    n++;
                }
            }
            data += "</div>\n"
                    + "                   <hr>"
                    + "            <div class='mul-p'>\n"
                    + "           <form class='NewPhotos' enctype='multipart/form-data'>\n"
                    + "               <div class='row my-4'>"
                    + "                    <div class='col-12 col-md-8 offset-md-4 text-right'>"
                    + "                       <input type='hidden' name='id' value='" + house.getId() + "' >"
                    + "                       <input type='hidden' name='house' value='newPhotos' >"
                    + "                       <input class='form-control' name='newPhotos' type='file' multiple>"
                    + "                       <button type='submit' class='mt-4 mx-2 btn btn-sm btn-primary'>Save Photos</button>"
                    + "                    </div>"
                    + "               </div>\n"
                    + "           </form>\n"
                    + "           </div>\n"
                    + "            \n"
                    + "           <div class=\"singleP\">\n"
                    + "                <form class='singlePhotoActionForm' enctype=\"multipart/form-data\">\n"
                    + "                    <input name='pid' type='hidden' class=\"changePhotoId\">\n"
                    + "                    <input name='house' type='hidden' value='singlePhoto' >\n"
                    + "                    <input type=\"file\" name='file' >\n"
                    + "                    <button class='btn btn-sm btn-primary'>Change Photo</button>\n"
                    + "                </form>\n"
                    + "           </div>\n"
                    + "         \n"
                    + "          \n"
                    + "       </div>";
        } else if (formType.equalsIgnoreCase("singlePhoto")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String pidParam = req.getParameter("pid");
            if (pidParam == null) {
                out.print(data);
                return;
            }
            Integer pid = parseId(pidParam);
            if (pid == null) {
                out.print(data);
                return;
            }
            List<HousePhotos> photos = EntityHelper.getByQuery("from HousePhotos where  id=?", pid);
            if (photos.isEmpty()) {
                data = "-1";
            } else if (!isOwnerOrAdmin(loginUser, photos.get(0).getHouse())) {
                data = "-1";
            } else {
                Part part = req.getPart("file");
                if (part != null && part.getSize() > 0) {
                    File file = new File(path + File.separator + photos.get(0).getName());
                    file.delete();

                    String name = Helper.getUniqueImageName("House");
                    Helper.saveTheImageToFolder(path + File.separator + name, part);
                    photos.get(0).setName(name);
                    EntityHelper.updateData(photos);
                    data += "0";
                } else {
                    data += "-1";
                }
            }
        } else if (formType.equalsIgnoreCase("editHouse")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String houseIdParam = req.getParameter("houseId");
            if (houseIdParam == null) {
                out.print(data);
                return;
            }
            int id;
            try {
                id = Integer.parseInt(houseIdParam);
            } catch (NumberFormatException e) {
                data = "-1";
                out.print(data);
                return;
            }
            List<House> houseList = EntityHelper.getByQuery("from House where id=?", id);
            if (houseList.isEmpty()) {
                data = "-1";
            } else if (!isOwnerOrAdmin(loginUser, houseList.get(0))) {
                // only the owner (or an admin) may edit the house
                data = "-1";
            } else {
                House house = houseList.get(0);
                String houseName = req.getParameter("House_name");
                house.setName(houseName == null ? "" : houseName.trim());
                String rentType = req.getParameter("Rent_type");
                house.setRentType(rentType == null ? house.getRentType() : rentType.trim());

                String housePrice = req.getParameter("House_price");
                if (housePrice != null) {
                    house.setRent(Integer.parseInt(housePrice));
                }
                String aminities = req.getParameter("animetie");
                house.setAminities(aminities == null ? house.getAminities() : aminities);

                String beds = req.getParameter("Beds");
                house.setBedNo(beds == null ? house.getBedNo() : beds);
                String bath = req.getParameter("Bath");
                house.setBathNo(bath == null ? house.getBathNo() : bath);
                String garage = req.getParameter("Garage");
                house.setGarageNo(garage == null ? house.getGarageNo() : garage);
                String district = req.getParameter("district");
                house.setDistrict(district == null ? house.getDistrict() : district);
                String discription = req.getParameter("Property_discription");
                house.setDiscription(discription == null ? house.getDiscription() : discription);
                String location = req.getParameter("Property_location");
                house.setAddress(location == null ? house.getAddress() : location);

                EntityHelper.updateData(houseList);
                data = "0";
                Part part = req.getPart("image");

                if (part != null && part.getSize() > 0) {
                    String coverIdParam = req.getParameter("CoverImg");
                    Integer coverId = parseId(coverIdParam);
                    if (coverId != null) {
                        List<HousePhotos> photos = EntityHelper.getByQuery("from HousePhotos where id=?", coverId);
                        if (!photos.isEmpty()) {
                            File file = new File(path + File.separator + photos.get(0).getName());
                            file.delete();

                            String name = Helper.getUniqueImageName("House");
                            Helper.saveTheImageToFolder(path + File.separator + name, part);
                            photos.get(0).setName(name);
                            EntityHelper.updateData(photos);
                        }
                    }
                    data = "0";
                }
            }
        } else if (formType.equalsIgnoreCase("delete")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String deleteIdParam = req.getParameter("deleteHouseId");
            if (deleteIdParam == null) {
                out.print(data);
                return;
            }
            Integer ownerId = parseId(deleteIdParam);
            List<HouseOwner> owner = ownerId == null
                    ? java.util.Collections.emptyList()
                    : EntityHelper.getByQuery("from HouseOwner where id=?", ownerId);
            if (!owner.isEmpty() && isOwnerOrAdmin(loginUser, owner.get(0))) {
                EntityHelper.deleteData(owner);
                data += "0";
            } else {
                data += "-1";
            }
        } else if (formType.equalsIgnoreCase("deletePhoto")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String deletePhotoIdParam = req.getParameter("deletePhotoId");
            if (deletePhotoIdParam == null) {
                out.print(data);
                return;
            }
            Integer photoId = parseId(deletePhotoIdParam);
            if (photoId == null) {
                data = "-1";
            } else {
                List<HousePhotos> photos = EntityHelper.getByQuery("from HousePhotos where id=?", photoId);
                if (photos.isEmpty()) {
                    data = "-1";
                } else if (!isOwnerOrAdmin(loginUser, photos.get(0).getHouse())) {
                    data = "-1";
                } else {
                    File file = new File(path + File.separator + photos.get(0).getName());
                    file.delete();
                    EntityHelper.deleteData(photos);
                    data = "0";
                }
            }
        } else if (formType.equalsIgnoreCase("newPhotos")) {
            if (loginUser == null) {
                out.print(data);
                return;
            }
            String idParam = req.getParameter("id");
            if (idParam == null) {
                out.print(data);
                return;
            }
            Integer houseId = parseId(idParam);
            List<House> houseList = houseId == null
                    ? java.util.Collections.emptyList()
                    : EntityHelper.getByQuery("from House where id=?", houseId);
            if (houseList.isEmpty() || !isOwnerOrAdmin(loginUser, houseList.get(0))) {
                data = "-1";
            } else {
                List<Part> parts = (List) req.getParts();
                List<HousePhotos> photos = new ArrayList<HousePhotos>();
                // only real file uploads (see propertyDataForm)
                for (Part p : parts) {
                    if (p.getSubmittedFileName() != null && !p.getSubmittedFileName().isEmpty()) {

                        String name = Helper.getUniqueImageName("House");
                        HousePhotos photosObj = new HousePhotos();
                        photosObj.setHouse(houseList.get(0));
                        photosObj.setName(name);
                        photos.add(photosObj);
                        //save photo to folder
                        Helper.saveTheImageToFolder(path + File.separator + name, p);
                    }
                }
                if (!EntityHelper.saveNewPhotos(photos)) {
                    data = "-1";
                } else {
                    data = "0";
                }
            }
        }
        out.print(data);
    }

    /**
     * Safely parses a numeric id parameter; returns null when the value
     * is missing or not a valid integer.
     */
    private Integer parseId(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isAdmin(User loginUser) {
        return loginUser != null && loginUser.getType() != null
                && loginUser.getType().equalsIgnoreCase("admin");
    }

    /**
     * True when the logged-in user owns the house/house-owner or is an
     * admin. Actions like edit/delete/photo-change must not be allowed
     * for other users (IDOR).
     */
    private boolean isOwnerOrAdmin(User loginUser, HouseOwner owner) {
        if (loginUser == null) {
            return false;
        }
        if (isAdmin(loginUser)) {
            return true;
        }
        return owner != null && owner.getOid() == loginUser.getId();
    }

    private boolean isOwnerOrAdmin(User loginUser, House house) {
        if (loginUser == null || house == null) {
            return false;
        }
        if (isAdmin(loginUser)) {
            return true;
        }
        HouseOwner owner = house.getHouseOwner();
        return owner != null && owner.getOid() == loginUser.getId();
    }

}
