package jash.entity;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class Local {
	
	private int countryId;
	private String countryCode;
	private int languageId;
	private int currencyId;
	private String currencySeparator;
	
	public static List<Local> get(String[] countryCodes) throws SQLException {
		
		String sql = "SELECT *"
				+ " FROM `countries`"
				+ " WHERE `CountryCode` IN ('"
				+ String.join("', '", countryCodes) + "')";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		List<Local> locales = new ArrayList<>();
		dq.query(sql);
		
		while (dq.next()) {
			
			locales.add(new Local(
					dq.getInt("CountryID"), dq.getString("CountryCode").toLowerCase(), 
					dq.getInt("LanguageID"), dq.getInt("CurrencyID"), dq.getString("CurrencySeparator")));
		}
		
		dq.close();
		return locales;
	}

	public Local(int country, String code, int language, int currency, String currencySep) {
		countryId = country;
		countryCode = code;
		languageId = language;
		currencyId = currency;
		currencySeparator = currencySep;
	}
	
	public int getCountryId() {
		return countryId;
	}
	
	public String getCountryCode() {
		return countryCode;
	}
	
	public int getLanguageId() {
		return languageId;
	}
	
	public int getCurrencyId() {
		return currencyId;
	}
	
	public String getCurrencySeparator() {
		return currencySeparator;
	}
}
