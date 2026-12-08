package io.ecourier.sdk;

import java.util.Objects;

/** Currency used for invoice amounts. */
public final class Currency {
  /** The {@code AED} value. */
  public static final Currency AED = new Currency("AED");

  /** The {@code AFN} value. */
  public static final Currency AFN = new Currency("AFN");

  /** The {@code ALL} value. */
  public static final Currency ALL = new Currency("ALL");

  /** The {@code AMD} value. */
  public static final Currency AMD = new Currency("AMD");

  /** The {@code AOA} value. */
  public static final Currency AOA = new Currency("AOA");

  /** The {@code ARS} value. */
  public static final Currency ARS = new Currency("ARS");

  /** The {@code AUD} value. */
  public static final Currency AUD = new Currency("AUD");

  /** The {@code AWG} value. */
  public static final Currency AWG = new Currency("AWG");

  /** The {@code AZN} value. */
  public static final Currency AZN = new Currency("AZN");

  /** The {@code BAM} value. */
  public static final Currency BAM = new Currency("BAM");

  /** The {@code BBD} value. */
  public static final Currency BBD = new Currency("BBD");

  /** The {@code BDT} value. */
  public static final Currency BDT = new Currency("BDT");

  /** The {@code BHD} value. */
  public static final Currency BHD = new Currency("BHD");

  /** The {@code BIF} value. */
  public static final Currency BIF = new Currency("BIF");

  /** The {@code BMD} value. */
  public static final Currency BMD = new Currency("BMD");

  /** The {@code BND} value. */
  public static final Currency BND = new Currency("BND");

  /** The {@code BOB} value. */
  public static final Currency BOB = new Currency("BOB");

  /** The {@code BRL} value. */
  public static final Currency BRL = new Currency("BRL");

  /** The {@code BSD} value. */
  public static final Currency BSD = new Currency("BSD");

  /** The {@code BTN} value. */
  public static final Currency BTN = new Currency("BTN");

  /** The {@code BWP} value. */
  public static final Currency BWP = new Currency("BWP");

  /** The {@code BYN} value. */
  public static final Currency BYN = new Currency("BYN");

  /** The {@code BZD} value. */
  public static final Currency BZD = new Currency("BZD");

  /** The {@code CAD} value. */
  public static final Currency CAD = new Currency("CAD");

  /** The {@code CDF} value. */
  public static final Currency CDF = new Currency("CDF");

  /** The {@code CHF} value. */
  public static final Currency CHF = new Currency("CHF");

  /** The {@code CLP} value. */
  public static final Currency CLP = new Currency("CLP");

  /** The {@code CNY} value. */
  public static final Currency CNY = new Currency("CNY");

  /** The {@code COP} value. */
  public static final Currency COP = new Currency("COP");

  /** The {@code CRC} value. */
  public static final Currency CRC = new Currency("CRC");

  /** The {@code CUP} value. */
  public static final Currency CUP = new Currency("CUP");

  /** The {@code CVE} value. */
  public static final Currency CVE = new Currency("CVE");

  /** The {@code CZK} value. */
  public static final Currency CZK = new Currency("CZK");

  /** The {@code DJF} value. */
  public static final Currency DJF = new Currency("DJF");

  /** The {@code DKK} value. */
  public static final Currency DKK = new Currency("DKK");

  /** The {@code DOP} value. */
  public static final Currency DOP = new Currency("DOP");

  /** The {@code DZD} value. */
  public static final Currency DZD = new Currency("DZD");

  /** The {@code EGP} value. */
  public static final Currency EGP = new Currency("EGP");

  /** The {@code ERN} value. */
  public static final Currency ERN = new Currency("ERN");

  /** The {@code ETB} value. */
  public static final Currency ETB = new Currency("ETB");

  /** The {@code EUR} value. */
  public static final Currency EUR = new Currency("EUR");

  /** The {@code FJD} value. */
  public static final Currency FJD = new Currency("FJD");

  /** The {@code FKP} value. */
  public static final Currency FKP = new Currency("FKP");

  /** The {@code GBP} value. */
  public static final Currency GBP = new Currency("GBP");

  /** The {@code GEL} value. */
  public static final Currency GEL = new Currency("GEL");

  /** The {@code GHS} value. */
  public static final Currency GHS = new Currency("GHS");

  /** The {@code GIP} value. */
  public static final Currency GIP = new Currency("GIP");

  /** The {@code GMD} value. */
  public static final Currency GMD = new Currency("GMD");

  /** The {@code GNF} value. */
  public static final Currency GNF = new Currency("GNF");

  /** The {@code GTQ} value. */
  public static final Currency GTQ = new Currency("GTQ");

  /** The {@code GYD} value. */
  public static final Currency GYD = new Currency("GYD");

  /** The {@code HKD} value. */
  public static final Currency HKD = new Currency("HKD");

  /** The {@code HNL} value. */
  public static final Currency HNL = new Currency("HNL");

  /** The {@code HTG} value. */
  public static final Currency HTG = new Currency("HTG");

  /** The {@code HUF} value. */
  public static final Currency HUF = new Currency("HUF");

  /** The {@code IDR} value. */
  public static final Currency IDR = new Currency("IDR");

  /** The {@code ILS} value. */
  public static final Currency ILS = new Currency("ILS");

  /** The {@code INR} value. */
  public static final Currency INR = new Currency("INR");

  /** The {@code IQD} value. */
  public static final Currency IQD = new Currency("IQD");

  /** The {@code IRR} value. */
  public static final Currency IRR = new Currency("IRR");

  /** The {@code ISK} value. */
  public static final Currency ISK = new Currency("ISK");

  /** The {@code JMD} value. */
  public static final Currency JMD = new Currency("JMD");

  /** The {@code JOD} value. */
  public static final Currency JOD = new Currency("JOD");

  /** The {@code JPY} value. */
  public static final Currency JPY = new Currency("JPY");

  /** The {@code KES} value. */
  public static final Currency KES = new Currency("KES");

  /** The {@code KGS} value. */
  public static final Currency KGS = new Currency("KGS");

  /** The {@code KHR} value. */
  public static final Currency KHR = new Currency("KHR");

  /** The {@code KMF} value. */
  public static final Currency KMF = new Currency("KMF");

  /** The {@code KPW} value. */
  public static final Currency KPW = new Currency("KPW");

  /** The {@code KRW} value. */
  public static final Currency KRW = new Currency("KRW");

  /** The {@code KWD} value. */
  public static final Currency KWD = new Currency("KWD");

  /** The {@code KYD} value. */
  public static final Currency KYD = new Currency("KYD");

  /** The {@code KZT} value. */
  public static final Currency KZT = new Currency("KZT");

  /** The {@code LAK} value. */
  public static final Currency LAK = new Currency("LAK");

  /** The {@code LBP} value. */
  public static final Currency LBP = new Currency("LBP");

  /** The {@code LKR} value. */
  public static final Currency LKR = new Currency("LKR");

  /** The {@code LRD} value. */
  public static final Currency LRD = new Currency("LRD");

  /** The {@code LSL} value. */
  public static final Currency LSL = new Currency("LSL");

  /** The {@code LYD} value. */
  public static final Currency LYD = new Currency("LYD");

  /** The {@code MAD} value. */
  public static final Currency MAD = new Currency("MAD");

  /** The {@code MDL} value. */
  public static final Currency MDL = new Currency("MDL");

  /** The {@code MGA} value. */
  public static final Currency MGA = new Currency("MGA");

  /** The {@code MKD} value. */
  public static final Currency MKD = new Currency("MKD");

  /** The {@code MMK} value. */
  public static final Currency MMK = new Currency("MMK");

  /** The {@code MNT} value. */
  public static final Currency MNT = new Currency("MNT");

  /** The {@code MOP} value. */
  public static final Currency MOP = new Currency("MOP");

  /** The {@code MRU} value. */
  public static final Currency MRU = new Currency("MRU");

  /** The {@code MUR} value. */
  public static final Currency MUR = new Currency("MUR");

  /** The {@code MVR} value. */
  public static final Currency MVR = new Currency("MVR");

  /** The {@code MWK} value. */
  public static final Currency MWK = new Currency("MWK");

  /** The {@code MXN} value. */
  public static final Currency MXN = new Currency("MXN");

  /** The {@code MYR} value. */
  public static final Currency MYR = new Currency("MYR");

  /** The {@code MZN} value. */
  public static final Currency MZN = new Currency("MZN");

  /** The {@code NAD} value. */
  public static final Currency NAD = new Currency("NAD");

  /** The {@code NGN} value. */
  public static final Currency NGN = new Currency("NGN");

  /** The {@code NIO} value. */
  public static final Currency NIO = new Currency("NIO");

  /** The {@code NOK} value. */
  public static final Currency NOK = new Currency("NOK");

  /** The {@code NPR} value. */
  public static final Currency NPR = new Currency("NPR");

  /** The {@code NZD} value. */
  public static final Currency NZD = new Currency("NZD");

  /** The {@code OMR} value. */
  public static final Currency OMR = new Currency("OMR");

  /** The {@code PAB} value. */
  public static final Currency PAB = new Currency("PAB");

  /** The {@code PEN} value. */
  public static final Currency PEN = new Currency("PEN");

  /** The {@code PGK} value. */
  public static final Currency PGK = new Currency("PGK");

  /** The {@code PHP} value. */
  public static final Currency PHP = new Currency("PHP");

  /** The {@code PKR} value. */
  public static final Currency PKR = new Currency("PKR");

  /** The {@code PLN} value. */
  public static final Currency PLN = new Currency("PLN");

  /** The {@code PYG} value. */
  public static final Currency PYG = new Currency("PYG");

  /** The {@code QAR} value. */
  public static final Currency QAR = new Currency("QAR");

  /** The {@code RON} value. */
  public static final Currency RON = new Currency("RON");

  /** The {@code RSD} value. */
  public static final Currency RSD = new Currency("RSD");

  /** The {@code RUB} value. */
  public static final Currency RUB = new Currency("RUB");

  /** The {@code RWF} value. */
  public static final Currency RWF = new Currency("RWF");

  /** The {@code SAR} value. */
  public static final Currency SAR = new Currency("SAR");

  /** The {@code SBD} value. */
  public static final Currency SBD = new Currency("SBD");

  /** The {@code SCR} value. */
  public static final Currency SCR = new Currency("SCR");

  /** The {@code SDG} value. */
  public static final Currency SDG = new Currency("SDG");

  /** The {@code SEK} value. */
  public static final Currency SEK = new Currency("SEK");

  /** The {@code SGD} value. */
  public static final Currency SGD = new Currency("SGD");

  /** The {@code SHP} value. */
  public static final Currency SHP = new Currency("SHP");

  /** The {@code SLE} value. */
  public static final Currency SLE = new Currency("SLE");

  /** The {@code SOS} value. */
  public static final Currency SOS = new Currency("SOS");

  /** The {@code SRD} value. */
  public static final Currency SRD = new Currency("SRD");

  /** The {@code SSP} value. */
  public static final Currency SSP = new Currency("SSP");

  /** The {@code STN} value. */
  public static final Currency STN = new Currency("STN");

  /** The {@code SVC} value. */
  public static final Currency SVC = new Currency("SVC");

  /** The {@code SYP} value. */
  public static final Currency SYP = new Currency("SYP");

  /** The {@code SZL} value. */
  public static final Currency SZL = new Currency("SZL");

  /** The {@code THB} value. */
  public static final Currency THB = new Currency("THB");

  /** The {@code TJS} value. */
  public static final Currency TJS = new Currency("TJS");

  /** The {@code TMT} value. */
  public static final Currency TMT = new Currency("TMT");

  /** The {@code TND} value. */
  public static final Currency TND = new Currency("TND");

  /** The {@code TOP} value. */
  public static final Currency TOP = new Currency("TOP");

  /** The {@code TRY} value. */
  public static final Currency TRY = new Currency("TRY");

  /** The {@code TTD} value. */
  public static final Currency TTD = new Currency("TTD");

  /** The {@code TWD} value. */
  public static final Currency TWD = new Currency("TWD");

  /** The {@code TZS} value. */
  public static final Currency TZS = new Currency("TZS");

  /** The {@code UAH} value. */
  public static final Currency UAH = new Currency("UAH");

  /** The {@code UGX} value. */
  public static final Currency UGX = new Currency("UGX");

  /** The {@code USD} value. */
  public static final Currency USD = new Currency("USD");

  /** The {@code UYU} value. */
  public static final Currency UYU = new Currency("UYU");

  /** The {@code UZS} value. */
  public static final Currency UZS = new Currency("UZS");

  /** The {@code VED} value. */
  public static final Currency VED = new Currency("VED");

  /** The {@code VES} value. */
  public static final Currency VES = new Currency("VES");

  /** The {@code VND} value. */
  public static final Currency VND = new Currency("VND");

  /** The {@code VUV} value. */
  public static final Currency VUV = new Currency("VUV");

  /** The {@code WST} value. */
  public static final Currency WST = new Currency("WST");

  /** The {@code XAF} value. */
  public static final Currency XAF = new Currency("XAF");

  /** The {@code XCD} value. */
  public static final Currency XCD = new Currency("XCD");

  /** The {@code XCG} value. */
  public static final Currency XCG = new Currency("XCG");

  /** The {@code XOF} value. */
  public static final Currency XOF = new Currency("XOF");

  /** The {@code XPF} value. */
  public static final Currency XPF = new Currency("XPF");

  /** The {@code YER} value. */
  public static final Currency YER = new Currency("YER");

  /** The {@code ZAR} value. */
  public static final Currency ZAR = new Currency("ZAR");

  /** The {@code ZMW} value. */
  public static final Currency ZMW = new Currency("ZMW");

  /** The {@code ZWG} value. */
  public static final Currency ZWG = new Currency("ZWG");

  private final String value;

  private Currency(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding Currency
   */
  public static Currency of(String value) {
    return new Currency(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Currency that && value.equals(that.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public String toString() {
    return value;
  }
}
