package jash.model;

public class Language {
	
	private static final int EN_UK = 1;
	private static final int EN_US = 2;
	private static final int DE_DE = 3;
	private static final int FR_FR = 4;
	private static final int IT_IT = 5;

	public static String getCode(int languageId) {
		
		switch (languageId) {
		case EN_UK:
			return "EN_UK";
		case EN_US:
			return "EN_US";
		case DE_DE:
			return "DE_DE";
		case FR_FR:
			return "FR_FR";
		case IT_IT:
			return "IT_IT";
		default:
			return "EN_UK";
		}
	}
}
