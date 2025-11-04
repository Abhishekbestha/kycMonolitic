<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 3:23 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lankapaytitle.png">
    <title>Authorize Signatory Enrollment | LankaPay</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/province.js"></script>
</head>
<body>
    <header>
        <nav class="navbar navbar-expand-lg bg-white border-bottom">
            <div class="container-fluid">
                <a class="navbar-brand p-0 m-0" href="#">
                    <img src="${pageContext.request.contextPath}/images/logotemplates/e4a1efd2760249b79b08d014cbcb8d9c.svg" id="rightlogo" class="logoImg object-fit-contain" width="40" height="40">
                </a>
                <button class="navbar-toggler" type="button" data-bs-toggle="offcanvas" data-bs-target="#offcanvasNavbar" aria-controls="offcanvasNavbar" aria-label="Toggle navigation">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="offcanvas offcanvas-end" tabindex="-1" id="offcanvasNavbar" aria-labelledby="offcanvasNavbarLabel">
                    <div class="offcanvas-header">
                        <h5 class="offcanvas-title" id="offcanvasNavbarLabel">Lankapay</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
                    </div>
                    <div class="offcanvas-body">
                        <div class="container-fluid">
                            <div class="row justify-content-end">
                                <div class="col-7 d-flex align-items-center justify-content-end">
                                    <div>
                                        <ul class="navbar-nav justify-content-end flex-grow-1 pe-3">
                                            <li class="nav-item">
                                                <a class="nav-link text-dark-subtle font-medium" target="_blank" href="https://www.lankapay.net/en/for-you">Personal</a>
                                            </li>
                                            <span class="px-1 d-none d-lg-block">
                                                                            <sup class="mt-12px d-block fs-5 lh-1">.</sup>
                                                                        </span>
                                            <li class="nav-item">
                                                <a class="nav-link text-dark-subtle font-medium" target="_blank" href="https://www.lankapay.net/en/for-business">Business</a>
                                            </li>
                                            <span class="px-1 d-none d-lg-block">
                                                                            <sup class="mt-12px d-block fs-5 lh-1">.</sup>
                                                                        </span>
                                            <li class="nav-item">
                                                <a class="nav-link text-dark-subtle font-medium" target="_blank" href="https://www.lankapay.net/en/about-us">About Us</a>
                                            </li>
                                        </ul>
                                    </div>
                                    <div>
                                        <a type="button" class="btn btn-outline-tertiary py-2 fs-8" href="https://www.lankapay.net/en/contact-us">
                                            Contact us
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </nav>
    </header>
    <main class="elp-main-section container-fluid pt-4">
        <div class="row justify-content-center">
            <div class="col-12 col-md-10 col-xl-9">
                <div class="row px-6px">
                    <div class="col-12 mb-2 text-center">
                        <h2 class="elp-stepsTitle">
                            Authorize Signatory Enrollment
                        </h2>
                        <p>
                            Fill in your identification, contact, and address details to proceed with signatory enrollment."
                        </p>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="fullname" class="elp-form-label">
                            Full Name
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" name="" value="" id="fullname" placeholder="Enter your full name" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label class="elp-form-label">
                            Gender
                            <span class="text-danger">*</span>
                        </label>
                        <div class="d-flex p-2px elp-rounded-base elp-border">
                            <div class="col-4 form-check ps-0 text-center mb-0">
                                <input class="form-check-input elp-radio-input d-none" type="radio" name="gender" id="male"
                                       value="Male" checked="">
                                <label class="form-check-label h-100 d-block elp-rounded-base cursor-pointer py-12px mt-0"
                                       for="male">
                                    Male
                                </label>
                            </div>
                            <div class="col-4 form-check ps-0 text-center mb-0">
                                <input class="form-check-input elp-radio-input d-none" type="radio" name="gender"
                                       id="female" value="Female">
                                <label class="form-check-label h-100 d-block elp-rounded-base cursor-pointer py-12px mt-0"
                                       for="female">
                                    Female
                                </label>
                            </div>
                            <div class="col-4 form-check ps-0 text-center mb-0">
                                <input class="form-check-input elp-radio-input d-none" type="radio" name="gender"
                                       id="others" value="Others">
                                <label class="form-check-label h-100 d-block elp-rounded-base cursor-pointer py-12px mt-0"
                                       for="others">
                                    Others
                                </label>
                            </div>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="txtDateOfBirth_1" class="elp-form-label">
                            Date of Birth
                            <span class="text-danger">*</span>
                        </label>
                        <div class="position-relative">
                            <input id="txtDateOfBirth_1" type="text" class="form-control"
                                   placeholder="DD/MM/YYYY" required="">
                            <i class="fa-solid fa-calendar position-absolute top-50 end-0 translate-middle-y me-2"></i>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="nic_number" class="elp-form-label">
                            NIC Number
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" name="" value="" id="nic_number" placeholder="Enter your NIC number" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="emp_id" class="elp-form-label">
                            Employee ID
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" name="" value="" id="emp_id" placeholder="Enter your employee Id" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="emp_designation" class="elp-form-label">
                            Employee Designation
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" name="" value="" id="emp_designation" placeholder="Enter your employee Id" required>
                    </div>
<%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
<%--                        <label for="mobile_number" class="elp-form-label">--%>
<%--                            Mobile Number--%>
<%--                            <span class="text-danger">*</span>--%>
<%--                        </label>--%>
<%--                        <input class="form-control" type="text" value="" id="mobile_number" required disabled>--%>
<%--                    </div>--%>
<%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
<%--                        <label for="emailID" class="elp-form-label">--%>
<%--                            Email ID--%>
<%--                            <span class="text-danger">*</span>--%>
<%--                        </label>--%>
<%--                        <input class="form-control" type="text" value="" id="emailID" required placeholder="" disabled>--%>
<%--                    </div>--%>
                </div>
                <hr style=" opacity: 0.05;" class="mb-0">
                <div class="row px-6px mt-3">
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="addressline1" class="elp-form-label">
                            Address Line 1
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="addressline1" required placeholder="Enter your address">
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="addressline2" class="elp-form-label">
                            Address Line 2
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="addressline2" required placeholder="Enter your address">
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="country_slt" class="elp-form-label fields-font">
                            Country
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box eSctr-select">
                            <select name="country" id="country_slt" class="form-select" autocomplete="off"
                                    disabled>
                                <option value="706" selected>Sri Lanka</option>
                                <option value="0">Select</option>
                                <option value="3">Afghanistan</option>
                                <option value="501">Aland Islands</option>
                                <option value="502">Albania</option>
                                <option value="503">Algeria</option>
                                <option value="504">American Samoa</option>
                                <option value="505">Andorra</option>
                                <option value="506">Angola</option>
                                <option value="507">Anguilla</option>
                                <option value="508">Antarctica</option>
                                <option value="509">Antigua And Barbuda</option>
                                <option value="510">Argentina</option>
                                <option value="511">Armenia</option>
                                <option value="512">Aruba</option>
                                <option value="513">Australia</option>
                                <option value="514">Austria</option>
                                <option value="515">Azerbaijan</option>
                                <option value="516">Bahamas</option>
                                <option value="517">Bahrain</option>
                                <option value="518">Bangladesh</option>
                                <option value="519">Barbados</option>
                                <option value="520">Belarus</option>
                                <option value="521">Belgium</option>
                                <option value="522">Belize</option>
                                <option value="25">Benin</option>
                                <option value="524">Bermuda</option>
                                <option value="525">Bhutan</option>
                                <option value="526">Bolivia, Plurinational State Of</option>
                                <option value="527">Bosnia And Herzegovina</option>
                                <option value="528">Botswana</option>
                                <option value="529">Bouvet Island</option>
                                <option value="530">Brazil</option>
                                <option value="531">British Indian Ocean Territory</option>
                                <option value="532">Brunei Darussalam</option>
                                <option value="533">Bulgaria</option>
                                <option value="534">Burkina Faso</option>
                                <option value="535">Burundi</option>
                                <option value="536">Cambodia</option>
                                <option value="537">Cameroon</option>
                                <option value="538">Canada</option>
                                <option value="539">Cape Verde</option>
                                <option value="540">Cayman Islands</option>
                                <option value="541">Central African Republic</option>
                                <option value="542">Chad</option>
                                <option value="543">Chile</option>
                                <option value="544">China</option>
                                <option value="545">Christmas Island</option>
                                <option value="546">Cocos (Keeling) Islands</option>
                                <option value="547">Colombia</option>
                                <option value="548">Comoros</option>
                                <option value="549">Congo</option>
                                <option value="550">Congo, The Democratic Republic Of The</option>
                                <option value="551">Cook Islands</option>
                                <option value="552">Costa Rica</option>
                                <option value="553">Cote D'Ivoire</option>
                                <option value="554">Croatia</option>
                                <option value="555">Cuba</option>
                                <option value="235">Curacao</option>
                                <option value="556">Cyprus</option>
                                <option value="557">Czech Republic</option>
                                <option value="558">Denmark</option>
                                <option value="559">Djibouti</option>
                                <option value="560">Dominica</option>
                                <option value="561">Dominican Republic</option>
                                <option value="562">Ecuador</option>
                                <option value="563">Egypt</option>
                                <option value="564">El Salvador</option>
                                <option value="565">Equatorial Guinea</option>
                                <option value="566">Eritrea</option>
                                <option value="567">Estonia</option>
                                <option value="568">Ethiopia</option>
                                <option value="569">Falkland Islands (Malvinas)</option>
                                <option value="570">Faroe Islands</option>
                                <option value="571">Fiji</option>
                                <option value="572">Finland</option>
                                <option value="75">France</option>
                                <option value="574">French Guiana</option>
                                <option value="575">French Polynesia</option>
                                <option value="576">French Southern Territories</option>
                                <option value="577">Gabon</option>
                                <option value="578">Gambia</option>
                                <option value="579">Georgia</option>
                                <option value="580">Germany</option>
                                <option value="581">Ghana</option>
                                <option value="582">Gibraltar</option>
                                <option value="583">Greece</option>
                                <option value="584">Greenland</option>
                                <option value="585">Grenada</option>
                                <option value="586">Guadeloupe</option>
                                <option value="587">Guam</option>
                                <option value="588">Guatemala</option>
                                <option value="589">Guernsey</option>
                                <option value="90">Guinea</option>
                                <option value="591">Guinea-Bissau</option>
                                <option value="592">Guyana</option>
                                <option value="593">Haiti</option>
                                <option value="594">Heard Island And Mcdonald Islands</option>
                                <option value="595">Holy See (Vatican City State)</option>
                                <option value="596">Honduras</option>
                                <option value="597">Hong Kong</option>
                                <option value="598">Hungary</option>
                                <option value="599">Iceland</option>
                                <option value="1">India</option>
                                <option value="100">Indonesia</option>
                                <option value="602">Iran, Islamic Republic Of</option>
                                <option value="102">Iraq</option>
                                <option value="604">Ireland</option>
                                <option value="605">Isle Of Man</option>
                                <option value="104">Israel</option>
                                <option value="607">Italy</option>
                                <option value="608">Jamaica</option>
                                <option value="107">Japan</option>
                                <option value="610">Jersey</option>
                                <option value="611">Jordan</option>
                                <option value="109">Kazakhstan</option>
                                <option value="613">Kenya</option>
                                <option value="614">Kiribati</option>
                                <option value="615">Korea, Democratic People'S Republic Of</option>
                                <option value="616">Korea, Republic Of</option>
                                <option value="617">Kuwait</option>
                                <option value="618">Kyrgyzstan</option>
                                <option value="619">Lao People'S Democratic Republic</option>
                                <option value="620">Latvia</option>
                                <option value="621">Lebanon</option>
                                <option value="622">Lesotho</option>
                                <option value="623">Liberia</option>
                                <option value="624">Libyan Arab Jamahiriya</option>
                                <option value="625">Liechtenstein</option>
                                <option value="626">Lithuania</option>
                                <option value="627">Luxembourg</option>
                                <option value="628">Macao</option>
                                <option value="629">Macedonia, The Former Yugoslav Republic Of</option>
                                <option value="630">Madagascar</option>
                                <option value="631">Malawi</option>
                                <option value="632">Malaysia</option>
                                <option value="633">Maldives</option>
                                <option value="634">Mali</option>
                                <option value="635">Malta</option>
                                <option value="636">Marshall Islands</option>
                                <option value="637">Martinique</option>
                                <option value="638">Mauritania</option>
                                <option value="639">Mauritius</option>
                                <option value="640">Mayotte</option>
                                <option value="641">Mexico</option>
                                <option value="642">Micronesia, Federated States Of</option>
                                <option value="643">Moldova, Republic Of</option>
                                <option value="644">Monaco</option>
                                <option value="645">Mongolia</option>
                                <option value="646">Montenegro</option>
                                <option value="647">Montserrat</option>
                                <option value="648">Morocco</option>
                                <option value="649">Mozambique</option>
                                <option value="650">Myanmar</option>
                                <option value="651">Namibia</option>
                                <option value="652">Nauru</option>
                                <option value="146">Nepal</option>
                                <option value="654">Netherlands</option>
                                <option value="655">Netherlands Antilles</option>
                                <option value="656">New Caledonia</option>
                                <option value="657">New Zealand</option>
                                <option value="658">Nicaragua</option>
                                <option value="659">Niger</option>
                                <option value="660">Nigeria</option>
                                <option value="661">Niue</option>
                                <option value="662">Norfolk Island</option>
                                <option value="663">Northern Mariana Islands</option>
                                <option value="664">Norway</option>
                                <option value="665">Oman</option>
                                <option value="666">Pakistan</option>
                                <option value="667">Palau</option>
                                <option value="668">Palestinian Territory, Occupied</option>
                                <option value="669">Panama</option>
                                <option value="670">Papua New Guinea</option>
                                <option value="671">Paraguay</option>
                                <option value="672">Peru</option>
                                <option value="673">Philippines</option>
                                <option value="674">Pitcairn</option>
                                <option value="675">Poland</option>
                                <option value="676">Portugal</option>
                                <option value="677">Puerto Rico</option>
                                <option value="678">Qatar</option>
                                <option value="679">Réunion</option>
                                <option value="680">Romania</option>
                                <option value="681">Russian Federation</option>
                                <option value="682">Rwanda</option>
                                <option value="683">Saint Barthélemy</option>
                                <option value="684">Saint Helena</option>
                                <option value="685">Saint Kitts And Nevis</option>
                                <option value="686">Saint Lucia</option>
                                <option value="687">Saint Martin</option>
                                <option value="688">Saint Pierre And Miquelon</option>
                                <option value="689">Saint Vincent And The Grenadines</option>
                                <option value="690">Samoa</option>
                                <option value="691">San Marino</option>
                                <option value="692">Sao Tome And Principe</option>
                                <option value="182">Saudi Arabia</option>
                                <option value="694">Senegal</option>
                                <option value="695">Serbia</option>
                                <option value="696">Seychelles</option>
                                <option value="697">Sierra Leone</option>
                                <option value="186">Singapore</option>
                                <option value="699">Slovakia</option>
                                <option value="700">Slovenia</option>
                                <option value="701">Solomon Islands</option>
                                <option value="702">Somalia</option>
                                <option value="703">South Africa</option>
                                <option value="704">South Georgia And The South Sandwich Islands</option>
                                <option value="746">South Sudan</option>
                                <option value="705">Spain</option>
                                <option value="706">Sri Lanka</option>
                                <option value="707">Sudan</option>
                                <option value="708">Suriname</option>
                                <option value="709">Svalbard And Jan Mayen</option>
                                <option value="710">Swaziland</option>
                                <option value="711">Sweden</option>
                                <option value="712">Switzerland</option>
                                <option value="713">Syrian Arab Republic</option>
                                <option value="714">Taiwan, Province Of China</option>
                                <option value="715">Tajikistan</option>
                                <option value="716">Tanzania, United Republic Of</option>
                                <option value="717">Thailand</option>
                                <option value="718">Timor-Leste</option>
                                <option value="719">Togo</option>
                                <option value="720">Tokelau</option>
                                <option value="721">Tonga</option>
                                <option value="722">Trinidad And Tobago</option>
                                <option value="723">Tunisia</option>
                                <option value="724">Turkey</option>
                                <option value="725">Turkmenistan</option>
                                <option value="726">Turks And Caicos Islands</option>
                                <option value="727">Tuvalu</option>
                                <option value="728">Uganda</option>
                                <option value="729">Ukraine</option>
                                <option value="730">United Arab Emirates</option>
                                <option value="731">United Kingdom</option>
                                <option value="215">United States</option>
                                <option value="733">United States Minor Outlying Islands</option>
                                <option value="734">Uruguay</option>
                                <option value="735">Uzbekistan</option>
                                <option value="736">Vanuatu</option>
                                <option value="737">Venezuela, Bolivarian Republic Of</option>
                                <option value="738">Viet Nam</option>
                                <option value="739">Virgin Islands, British</option>
                                <option value="740">Virgin Islands, U.S.</option>
                                <option value="741">Wallis And Futuna</option>
                                <option value="742">Western Sahara</option>
                                <option value="743">Yemen</option>
                                <option value="744">Zambia</option>
                                <option value="745">Zimbabwe</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" id="stateDiv">
                        <label for="state_slt" class="elp-form-label fields-font">
                            State/Province
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box eSctr-select">
                            <select name="state" id="state_slt" class="form-select" autocomplete="off">
                                <option value="">Select Province</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="pincode_slt" class="elp-form-label fields-font">
                            Postal Code / Zip Code
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box eSctr-select">
                            <select name="pincode_slt" id="pincode_slt" class="form-select" autocomplete="off"
                                    disabled>
                                <option value="">Select Postal Code</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" id="cityDiv">
                        <label for="city_txt" class="elp-form-label fields-font">
                            City
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box">
                            <input name="city" id="city_txt" placeholder="City" type="text"
                                   class="form-control">
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px display-none" id="billingCityDiv">
                </div>
            </div>
        </div>
    </main>

    <!-- Footer Start -->
    <footer class="p-0 position-fixed bottom-0 z-99 w-100">
        <div class="progress-container p-0">
            <div class="progress-track"></div>
            <div class="progress-fill" id="progressFill"></div>
            <div class="progress-segment step"></div>
        </div>
        <div class="footer-section bg-body-tertiary py-12px px-md-12px">
            <div class="container-fluid container-xxxl">
                <div class="row">
                    <div class="col-12 d-flex justify-content-between align-items-center">
<%--                        <a href="" class="text-decoration-underline font-medium fs-7">Back</a>--%>
                        <div class="d-flex align-items-center gap-2">
                            <a class="btn btn-primary px-4 fs-7" id="btn_proceed_org_auth_enroll">Next</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>
    <!-- Footer End -->

<input type="hidden" id="txn">
<input type="hidden" id="block">

<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/existing-org-auth-sig/existing-org-auth-signatory-enroll.js"></script>
</body>
</html>
