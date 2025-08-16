package com.cms.CMSMicroservice.helperModel;

public class Methods {

	public static String maskCardNumber(String cardNumber) {
		if (cardNumber == null || cardNumber.length() < 4)
			return "****";
		return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
	}

}
