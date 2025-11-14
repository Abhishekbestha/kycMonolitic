package com.kyc.service.sql;

import com.kyc.core.utils.CommonUtils;
import com.kyc.model.Country;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProvinceSql {

    /**
     * Fetch all active countries from mas_countries table
     *
     * @return List of Country objects containing country ID, name, and code (ISO 3166-1 alpha-2)
     */
    public static List<Country> fetchCountries() {
        List<Country> countries = new ArrayList<>();
        String query = "SELECT country_id, country_name, country_code FROM mas_countries WHERE is_active = 1 ORDER BY country_name";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer countryId = rs.getInt("country_id");
                String countryName = rs.getString("country_name");
                String countryCode = rs.getString("country_code");

                if (countryName != null && !countryName.isEmpty()) {
                    Country country = new Country(countryId, countryName, countryCode);
                    countries.add(country);
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("ProvinceSql", e);
        }

        return countries;
    }

    /**
     * Fetch country details by country ID
     *
     * @param countryId Country ID
     * @return Country object with ID, name, and code, or null if not found
     */
    public static Country fetchCountryById(String countryId) {
        Country country = null;
        String query = "SELECT country_id, country_name, country_code FROM mas_countries WHERE country_id = ? AND is_active = 1";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, countryId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Integer id = rs.getInt("country_id");
                    String countryName = rs.getString("country_name");
                    String countryCode = rs.getString("country_code");
                    country = new Country(id, countryName, countryCode);
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("ProvinceSql", e);
        }

        return country;
    }

    public static List<String> fetchProvince() {
        List<String> provinces = new ArrayList<>();
        String query = "SELECT DISTINCT province FROM mas_post_offices ORDER BY province";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String province = rs.getString("province");
                if (province != null && !province.isEmpty()) {
                    provinces.add(province);
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }

        return provinces;
    }

    /**
     * Fetch post codes by province
     *
     * @param province Province name
     * @return List of post codes for the given province
     */
    public static List<String> fetchPostCode(String province) {
        List<String> postCodes = new ArrayList<>();
        String query = "SELECT DISTINCT post_code FROM mas_post_offices WHERE province = ? ORDER BY post_code";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, province);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String postCode = rs.getString("post_code");
                    if (postCode != null && !postCode.isEmpty()) {
                        postCodes.add(postCode);
                    }
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }

        return postCodes;
    }

    /**
     * Fetch post offices by post code
     *
     * @param postCode Post code
     * @return List of post offices for the given post code
     */
    public static List<String> fetchPostOffice(String postCode) {
        List<String> postOffices = new ArrayList<>();
        String query = "SELECT DISTINCT post_office FROM mas_post_offices WHERE post_code = ? ORDER BY post_office";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, postCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String postOffice = rs.getString("post_office");
                    if (postOffice != null && !postOffice.isEmpty()) {
                        postOffices.add(postOffice);
                    }
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return postOffices;
    }

}