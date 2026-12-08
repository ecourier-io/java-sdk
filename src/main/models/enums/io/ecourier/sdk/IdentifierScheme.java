package io.ecourier.sdk;

import java.util.Objects;

/** Identifies the issuing scheme of a participant identifier. */
public final class IdentifierScheme {
  /** The {@code DUNS} value. */
  public static final IdentifierScheme DUNS = new IdentifierScheme("DUNS");

  /** The {@code EU:NAL} value. */
  public static final IdentifierScheme EU_NAL = new IdentifierScheme("EU:NAL");

  /** The {@code EU:REID} value. */
  public static final IdentifierScheme EU_REID = new IdentifierScheme("EU:REID");

  /** The {@code EU:VAT} value. */
  public static final IdentifierScheme EU_VAT = new IdentifierScheme("EU:VAT");

  /** The {@code GLN} value. */
  public static final IdentifierScheme GLN = new IdentifierScheme("GLN");

  /** The {@code GS1} value. */
  public static final IdentifierScheme GS1 = new IdentifierScheme("GS1");

  /** The {@code IBAN} value. */
  public static final IdentifierScheme IBAN = new IdentifierScheme("IBAN");

  /** The {@code LEI} value. */
  public static final IdentifierScheme LEI = new IdentifierScheme("LEI");

  /** The {@code SPIS} value. */
  public static final IdentifierScheme SPIS = new IdentifierScheme("SPIS");

  /** The {@code UBLBE} value. */
  public static final IdentifierScheme UBLBE = new IdentifierScheme("UBLBE");

  /** The {@code AD:VAT} value. */
  public static final IdentifierScheme AD_VAT = new IdentifierScheme("AD:VAT");

  /** The {@code AE:TIN} value. */
  public static final IdentifierScheme AE_TIN = new IdentifierScheme("AE:TIN");

  /** The {@code AL:VAT} value. */
  public static final IdentifierScheme AL_VAT = new IdentifierScheme("AL:VAT");

  /** The {@code AT:CID} value. */
  public static final IdentifierScheme AT_CID = new IdentifierScheme("AT:CID");

  /** The {@code AT:GOV} value. */
  public static final IdentifierScheme AT_GOV = new IdentifierScheme("AT:GOV");

  /** The {@code AT:KUR} value. */
  public static final IdentifierScheme AT_KUR = new IdentifierScheme("AT:KUR");

  /** The {@code AT:VAT} value. */
  public static final IdentifierScheme AT_VAT = new IdentifierScheme("AT:VAT");

  /** The {@code AU:ABN} value. */
  public static final IdentifierScheme AU_ABN = new IdentifierScheme("AU:ABN");

  /** The {@code BA:VAT} value. */
  public static final IdentifierScheme BA_VAT = new IdentifierScheme("BA:VAT");

  /** The {@code BE:EN} value. */
  public static final IdentifierScheme BE_EN = new IdentifierScheme("BE:EN");

  /** The {@code BE:VAT} value. */
  public static final IdentifierScheme BE_VAT = new IdentifierScheme("BE:VAT");

  /** The {@code BG:VAT} value. */
  public static final IdentifierScheme BG_VAT = new IdentifierScheme("BG:VAT");

  /** The {@code CH:UIDB} value. */
  public static final IdentifierScheme CH_UIDB = new IdentifierScheme("CH:UIDB");

  /** The {@code CH:VAT} value. */
  public static final IdentifierScheme CH_VAT = new IdentifierScheme("CH:VAT");

  /** The {@code CY:VAT} value. */
  public static final IdentifierScheme CY_VAT = new IdentifierScheme("CY:VAT");

  /** The {@code CZ:VAT} value. */
  public static final IdentifierScheme CZ_VAT = new IdentifierScheme("CZ:VAT");

  /** The {@code DE:GEBA} value. */
  public static final IdentifierScheme DE_GEBA = new IdentifierScheme("DE:GEBA");

  /** The {@code DE:LWID} value. */
  public static final IdentifierScheme DE_LWID = new IdentifierScheme("DE:LWID");

  /** The {@code DE:VAT} value. */
  public static final IdentifierScheme DE_VAT = new IdentifierScheme("DE:VAT");

  /** The {@code DK:CVR} value. */
  public static final IdentifierScheme DK_CVR = new IdentifierScheme("DK:CVR");

  /** The {@code DK:P} value. */
  public static final IdentifierScheme DK_P = new IdentifierScheme("DK:P");

  /** The {@code DK:SE} value. */
  public static final IdentifierScheme DK_SE = new IdentifierScheme("DK:SE");

  /** The {@code EE:CC} value. */
  public static final IdentifierScheme EE_CC = new IdentifierScheme("EE:CC");

  /** The {@code EE:VAT} value. */
  public static final IdentifierScheme EE_VAT = new IdentifierScheme("EE:VAT");

  /** The {@code ES:VAT} value. */
  public static final IdentifierScheme ES_VAT = new IdentifierScheme("ES:VAT");

  /** The {@code FI:OVT2} value. */
  public static final IdentifierScheme FI_OVT2 = new IdentifierScheme("FI:OVT2");

  /** The {@code FR:CTC} value. */
  public static final IdentifierScheme FR_CTC = new IdentifierScheme("FR:CTC");

  /** The {@code FR:SIRENE} value. */
  public static final IdentifierScheme FR_SIRENE = new IdentifierScheme("FR:SIRENE");

  /** The {@code FR:SIRET} value. */
  public static final IdentifierScheme FR_SIRET = new IdentifierScheme("FR:SIRET");

  /** The {@code FR:VAT} value. */
  public static final IdentifierScheme FR_VAT = new IdentifierScheme("FR:VAT");

  /** The {@code GB:VAT} value. */
  public static final IdentifierScheme GB_VAT = new IdentifierScheme("GB:VAT");

  /** The {@code GR:VAT} value. */
  public static final IdentifierScheme GR_VAT = new IdentifierScheme("GR:VAT");

  /** The {@code HR:VAT} value. */
  public static final IdentifierScheme HR_VAT = new IdentifierScheme("HR:VAT");

  /** The {@code HU:VAT} value. */
  public static final IdentifierScheme HU_VAT = new IdentifierScheme("HU:VAT");

  /** The {@code IE:VAT} value. */
  public static final IdentifierScheme IE_VAT = new IdentifierScheme("IE:VAT");

  /** The {@code IS:KT} value. */
  public static final IdentifierScheme IS_KT = new IdentifierScheme("IS:KT");

  /** The {@code IS:KTNR} value. */
  public static final IdentifierScheme IS_KTNR = new IdentifierScheme("IS:KTNR");

  /** The {@code IT:CFI} value. */
  public static final IdentifierScheme IT_CFI = new IdentifierScheme("IT:CFI");

  /** The {@code IT:COD} value. */
  public static final IdentifierScheme IT_COD = new IdentifierScheme("IT:COD");

  /** The {@code IT:CUUO} value. */
  public static final IdentifierScheme IT_CUUO = new IdentifierScheme("IT:CUUO");

  /** The {@code IT:FTI} value. */
  public static final IdentifierScheme IT_FTI = new IdentifierScheme("IT:FTI");

  /** The {@code IT:SECETI} value. */
  public static final IdentifierScheme IT_SECETI = new IdentifierScheme("IT:SECETI");

  /** The {@code IT:SIA} value. */
  public static final IdentifierScheme IT_SIA = new IdentifierScheme("IT:SIA");

  /** The {@code IT:IVA} value. */
  public static final IdentifierScheme IT_IVA = new IdentifierScheme("IT:IVA");

  /** The {@code JP:IIN} value. */
  public static final IdentifierScheme JP_IIN = new IdentifierScheme("JP:IIN");

  /** The {@code JP:SST} value. */
  public static final IdentifierScheme JP_SST = new IdentifierScheme("JP:SST");

  /** The {@code LI:VAT} value. */
  public static final IdentifierScheme LI_VAT = new IdentifierScheme("LI:VAT");

  /** The {@code LT:LEC} value. */
  public static final IdentifierScheme LT_LEC = new IdentifierScheme("LT:LEC");

  /** The {@code LT:VAT} value. */
  public static final IdentifierScheme LT_VAT = new IdentifierScheme("LT:VAT");

  /** The {@code LU:MAT} value. */
  public static final IdentifierScheme LU_MAT = new IdentifierScheme("LU:MAT");

  /** The {@code LU:VAT} value. */
  public static final IdentifierScheme LU_VAT = new IdentifierScheme("LU:VAT");

  /** The {@code LV:URN} value. */
  public static final IdentifierScheme LV_URN = new IdentifierScheme("LV:URN");

  /** The {@code LV:VAT} value. */
  public static final IdentifierScheme LV_VAT = new IdentifierScheme("LV:VAT");

  /** The {@code MC:VAT} value. */
  public static final IdentifierScheme MC_VAT = new IdentifierScheme("MC:VAT");

  /** The {@code ME:VAT} value. */
  public static final IdentifierScheme ME_VAT = new IdentifierScheme("ME:VAT");

  /** The {@code MK:VAT} value. */
  public static final IdentifierScheme MK_VAT = new IdentifierScheme("MK:VAT");

  /** The {@code MT:VAT} value. */
  public static final IdentifierScheme MT_VAT = new IdentifierScheme("MT:VAT");

  /** The {@code MY:EIF} value. */
  public static final IdentifierScheme MY_EIF = new IdentifierScheme("MY:EIF");

  /** The {@code NG:TID} value. */
  public static final IdentifierScheme NG_TID = new IdentifierScheme("NG:TID");

  /** The {@code NL:KVK} value. */
  public static final IdentifierScheme NL_KVK = new IdentifierScheme("NL:KVK");

  /** The {@code NL:OINO} value. */
  public static final IdentifierScheme NL_OINO = new IdentifierScheme("NL:OINO");

  /** The {@code NL:VAT} value. */
  public static final IdentifierScheme NL_VAT = new IdentifierScheme("NL:VAT");

  /** The {@code NO:ORG} value. */
  public static final IdentifierScheme NO_ORG = new IdentifierScheme("NO:ORG");

  /** The {@code NO:VAT} value. */
  public static final IdentifierScheme NO_VAT = new IdentifierScheme("NO:VAT");

  /** The {@code OM:VAT} value. */
  public static final IdentifierScheme OM_VAT = new IdentifierScheme("OM:VAT");

  /** The {@code PL:VAT} value. */
  public static final IdentifierScheme PL_VAT = new IdentifierScheme("PL:VAT");

  /** The {@code PT:VAT} value. */
  public static final IdentifierScheme PT_VAT = new IdentifierScheme("PT:VAT");

  /** The {@code RO:VAT} value. */
  public static final IdentifierScheme RO_VAT = new IdentifierScheme("RO:VAT");

  /** The {@code RS:VAT} value. */
  public static final IdentifierScheme RS_VAT = new IdentifierScheme("RS:VAT");

  /** The {@code SE:ORGNR} value. */
  public static final IdentifierScheme SE_ORGNR = new IdentifierScheme("SE:ORGNR");

  /** The {@code SG:UEN} value. */
  public static final IdentifierScheme SG_UEN = new IdentifierScheme("SG:UEN");

  /** The {@code SI:VAT} value. */
  public static final IdentifierScheme SI_VAT = new IdentifierScheme("SI:VAT");

  /** The {@code SK:DIC} value. */
  public static final IdentifierScheme SK_DIC = new IdentifierScheme("SK:DIC");

  /** The {@code SK:VAT} value. */
  public static final IdentifierScheme SK_VAT = new IdentifierScheme("SK:VAT");

  /** The {@code SM:VAT} value. */
  public static final IdentifierScheme SM_VAT = new IdentifierScheme("SM:VAT");

  /** The {@code TR:VAT} value. */
  public static final IdentifierScheme TR_VAT = new IdentifierScheme("TR:VAT");

  /** The {@code US:EIN} value. */
  public static final IdentifierScheme US_EIN = new IdentifierScheme("US:EIN");

  /** The {@code VA:VAT} value. */
  public static final IdentifierScheme VA_VAT = new IdentifierScheme("VA:VAT");

  private final String value;

  private IdentifierScheme(String value) {
    this.value = Objects.requireNonNull(value);
  }

  /**
   * Preserves any wire value, including values introduced after this release.
   *
   * @param value value on the wire
   * @return the corresponding IdentifierScheme
   */
  public static IdentifierScheme of(String value) {
    return new IdentifierScheme(value);
  }

  /** {@return the value used by the API} */
  public String value() {
    return value;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof IdentifierScheme that && value.equals(that.value);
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
