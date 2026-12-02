/*
 * This servlet manage the registration,login and logout task...
 */
package Servlet;

import HelperClasses.EmailManager;
import HelperClasses.EntityHelper;
import HelperClasses.Helper;
import HelperClasses.PasswordEncodeDecode;
import entities.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

@MultipartConfig
public class LoginRegisterServlet extends HttpServlet {
    HttpSession httpSession;

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        res.setContentType("text/html;charset=UTF-8");
        String formType = req.getParameter("form_type");
        httpSession = req.getSession();
        System.out.println(" formtype : " + formType);
        if (formType == null) {
            return;
        }
        // Upload directory resolved from the web application itself.
        // The previous hard-coded "D:\TODO\web\files\images\UserImg"
        // path only existed on the developer's machine.
        String path = Helper.getWebImagePath(req, "files/images/UserImg");
        PrintWriter out = res.getWriter();
        if (formType.equalsIgnoreCase("login")) {
            //login managment is here
            String email = req.getParameter("l-email");
            String password = req.getParameter("l-password");
            try {
                if (email == null || password == null) {
                    out.print("-1");
                    return;
                }
                // parameterised query - the old string concatenation was
                // injectable and also crashed on quotes in the input
                List<User> u = EntityHelper.getByQuery(
                        "from User where email=? and password=?", email, password);
                if (u.size() == 0) {
                    out.print("-1");
                } else {
                    // verify with the real hash (supports legacy Base64)
                    for (User user : u) {
                        if (PasswordEncodeDecode.isPasswordMatch(password, user.getPassword())) {
                            // prevent session fixation on login
                            req.changeSessionId();
                            httpSession = req.getSession();
                            httpSession.setAttribute("loginUser", user);
                            out.print(user.getType());
                            return;
                        }
                    }
                    out.print("-1");
                }
            } catch (Exception e) {
                out.print("1");
            }
        } else if (formType.equalsIgnoreCase("register")) {
            //register management is here
            String name = req.getParameter("r-name");
            String email = req.getParameter("r-email");
            String phone = req.getParameter("r-phone");
            String mobile = req.getParameter("r-mobile");
            String pass1 = req.getParameter("r-pass1");
            String pass2 = req.getParameter("r-pass2");
            String district = req.getParameter("district");
            String tal = req.getParameter("tal");
            String addr = req.getParameter("r-addr");

            if (name == null || email == null || pass1 == null
                    || pass2 == null || district == null || tal == null || addr == null) {
                out.print("-1");
                return;
            }
            // server side validation of the confirm password (the old
            // code ignored r-pass2 completely)
            if (!pass1.equals(pass2)) {
                out.print("-1");
                return;
            }
            // reject duplicate email addresses
            List<User> existing = EntityHelper.getByQuery("from User where email=?", email.trim());
            if (!existing.isEmpty()) {
                out.print("-1");
                return;
            }
            Part part = req.getPart("r-pic");
            String encPassword = PasswordEncodeDecode.getEncodedString(pass1);
            User user;
            if (part == null || part.getSize() == 0) {
                user = new User(name.trim(), email.trim(),
                        phone == null ? "" : phone.trim(),
                        mobile == null ? "" : mobile.trim(),
                        encPassword, district.trim(), tal.trim(), addr.trim(), "default.png", "normal");
                httpSession.removeAttribute("otp");
                httpSession.removeAttribute("otpEmail");
            } else {
                httpSession.removeAttribute("otp");
                httpSession.removeAttribute("otpEmail");
                // unique, positive file name (rand.nextInt() without a
                // bound produced negative names like user--123.jpg)
                String picName = Helper.getUniqueImageName("user");
                user = new User(name.trim(), email.trim(),
                        phone == null ? "" : phone.trim(),
                        mobile == null ? "" : mobile.trim(),
                        encPassword, district.trim(), tal.trim(), addr.trim(), picName, "normal");
                Helper.saveTheImageToFolder(path + java.io.File.separator + picName, part);
            }
            try {
                java.util.List<User> uList = new java.util.ArrayList<User>();
                uList.add(user);
                if (!EntityHelper.saveNewData(uList)) {
                    out.print("-1");
                }
            } catch (Exception e) {
                e.printStackTrace();
                out.print("-1");
            }

        } //if(register) End
        else if (formType.equalsIgnoreCase("logout")) {
            //logout code
            httpSession.removeAttribute("loginUser");
            httpSession.setAttribute("logoutAction", "done");

        } else if (formType.equalsIgnoreCase("generateOtp")) {
            //OTP related code
            String toEmail = req.getParameter("to");
            String otpEmail = (String) httpSession.getAttribute("otpEmail");
            boolean flag = false;
            Timer timer = new Timer();
            TimerTask task = new TimerTask() {
                public void run() {
                    httpSession.removeAttribute("otp");
                    httpSession.removeAttribute("otpEmail");
                }
            };
            if (toEmail == null || toEmail.trim().isEmpty()) {
                out.print("-1");
                return;
            }
            if (!toEmail.equalsIgnoreCase(otpEmail) && httpSession.getAttribute("otpEmail") != null) {
                System.out.println("Email changed");
                httpSession.removeAttribute("otp");
                httpSession.removeAttribute("otpEmail");
                flag = true;
            }
            if (httpSession.getAttribute("otp") == null) {
                int otp = Helper.getRandomeNumber(1000000);
                // keep leading zeros so the OTP is always 6 digits
                String otpString = String.format("%06d", otp);
                // store the zero-padded value so "oldCounter" responses
                // match the string the user was shown the first time
                httpSession.setAttribute("otp", otpString);
                httpSession.setAttribute("otpEmail", toEmail);
                String to = toEmail;
                String from = "rkpro2021@gmail.com";
                String subject = "RkRent OTP";
                String message = "<html>Dear user ,your OTP is <b>" + otpString + "</b> please not share .</html>";
                EmailManager.sentEmail(from, to, subject, message, false, null);
                if (flag) {
                    out.print(otpString + "/removeCounter");
                } else {
                    out.print(otpString + "/active");
                }
                timer.schedule(task, 124000);//otp invalid when 2 min
            } else {
                out.print(httpSession.getAttribute("otp") + " /oldCounter");
            }
        }
    }

}
