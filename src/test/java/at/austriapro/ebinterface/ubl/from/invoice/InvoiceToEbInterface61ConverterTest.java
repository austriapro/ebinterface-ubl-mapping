/*
 * Copyright (c) 2010-2015 Bundesrechenzentrum GmbH - www.brz.gv.at
 * Copyright (c) 2015-2026 AUSTRIAPRO - www.austriapro.at
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package at.austriapro.ebinterface.ubl.from.invoice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.time.LocalDate;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;

import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsHashSet;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsSet;
import com.helger.diagnostics.error.level.EErrorLevel;
import com.helger.diagnostics.error.list.ErrorList;
import com.helger.diagnostics.error.list.IErrorList;
import com.helger.ebinterface.EbInterface61Marshaller;
import com.helger.ebinterface.v61.Ebi61InvoiceType;
import com.helger.ebinterface.v61.Ebi61ListLineItemType;
import com.helger.ebinterface.v61.Ebi61TaxItemType;
import com.helger.io.file.FileOperations;
import com.helger.io.file.FileSystemIterator;
import com.helger.io.file.FilenameHelper;
import com.helger.io.file.IFileFilter;
import com.helger.io.resource.FileSystemResource;
import com.helger.io.resource.IReadableResource;
import com.helger.ubl21.UBL21Marshaller;

import at.austriapro.ebinterface.ubl.from.MockEbi61Marshaller;
import at.austriapro.ebinterface.ubl.from.ToEbinterfaceSettings;
import at.austriapro.ebinterface.ubl.to.EbInterface61ToInvoiceConverter;
import oasis.names.specification.ubl.schema.xsd.commonaggregatecomponents_21.InvoiceLineType;
import oasis.names.specification.ubl.schema.xsd.commonaggregatecomponents_21.OrderReferenceType;
import oasis.names.specification.ubl.schema.xsd.commonaggregatecomponents_21.PartyType;
import oasis.names.specification.ubl.schema.xsd.invoice_21.InvoiceType;

/**
 * Test class for class {@link InvoiceToEbInterface61Converter}.
 *
 * @author Philip Helger
 */
public final class InvoiceToEbInterface61ConverterTest
{
  private static final Logger LOGGER = LoggerFactory.getLogger (InvoiceToEbInterface61ConverterTest.class);
  private static final String TARGET_FOLDER = "generated/ubl-to-ebi61-files/";

  private static final ICommonsSet <String> IGNORED_FILES = new CommonsHashSet <> ("test-paymentmeans-code-49.xml");
  private static final String PATH_UBL = "src/test/resources/external/ubl/";
  private static final String COMMENT_EXEMPT = "USt-befreit gemäß § xxx";

  @Before
  public void onInit ()
  {
    FileOperations.createDirRecursiveIfNotExisting (new File (TARGET_FOLDER));
  }

  @Test
  public void testConvertPeppolInvoiceLax ()
  {
    final ICommonsList <IReadableResource> aTestFiles = new CommonsArrayList <> ();
    for (final File aFile : new FileSystemIterator (new File (PATH_UBL + "invoice")).withFilter (IFileFilter
                                                                                                            .filenameEndsWith (".xml")))
      if (!IGNORED_FILES.contains (aFile.getName ()))
        aTestFiles.add (new FileSystemResource (aFile));

    // For all Peppol test invoices
    for (final IReadableResource aRes : aTestFiles)
    {
      LOGGER.info (aRes.getPath ());
      assertTrue (aRes.exists ());

      // Read UBL
      final InvoiceType aUBLInvoice = UBL21Marshaller.invoice ().read (aRes);
      assertNotNull (aUBLInvoice);

      // Convert to ebInterface
      final ErrorList aErrorList = new ErrorList ();
      final Ebi61InvoiceType aEbInvoice = new InvoiceToEbInterface61Converter (Locale.GERMANY,
                                                                               Locale.GERMANY,
                                                                               new ToEbinterfaceSettings ()).convertToEbInterface (aUBLInvoice,
                                                                                                                                   aErrorList);
      assertTrue (aRes.getPath () + ": " + aErrorList.toString (),
                  aErrorList.isEmpty () || aErrorList.getMostSevereErrorLevel ().isLT (EErrorLevel.ERROR));
      assertNotNull (aEbInvoice);

      if (!aErrorList.isEmpty () && aErrorList.getMostSevereErrorLevel ().isGE (EErrorLevel.WARN))
        LOGGER.info ("  " + aErrorList.toString ());

      // Convert ebInterface to XML
      assertTrue (new MockEbi61Marshaller ().write (aEbInvoice,
                                                    new File (TARGET_FOLDER +
                                                              FilenameHelper.getWithoutPath (aRes.getPath ())))
                                            .isSuccess ());
    }
  }

  @Test
  public void testConvertPeppolInvoiceERB ()
  {
    final ICommonsList <IReadableResource> aTestFiles = new CommonsArrayList <> ();
    for (final File aFile : new FileSystemIterator (new File (PATH_UBL + "invoice")).withFilter (IFileFilter
                                                                                                            .filenameEndsWith (".xml")))
      if (!IGNORED_FILES.contains (aFile.getName ()))
        aTestFiles.add (new FileSystemResource (aFile));

    // For all Peppol test invoices
    for (final IReadableResource aRes : aTestFiles)
    {
      LOGGER.info (aRes.getPath ());
      assertTrue (aRes.exists ());

      // Read UBL
      final InvoiceType aUBLInvoice = UBL21Marshaller.invoice ().read (aRes);
      assertNotNull (aUBLInvoice);

      // Convert to ebInterface
      final ErrorList aErrorList = new ErrorList ();
      final Ebi61InvoiceType aEbInvoice = new InvoiceToEbInterface61Converter (Locale.GERMANY,
                                                                               Locale.GERMANY,
                                                                               ToEbinterfaceSettings.getERechnungGvAtSettings ()).convertToEbInterface (aUBLInvoice,
                                                                                                                                                        aErrorList);
      assertTrue (aRes.getPath () + ": " + aErrorList.toString (),
                  aErrorList.getMostSevereErrorLevel ().isLT (EErrorLevel.ERROR));
      assertNotNull (aEbInvoice);

      if (aErrorList.getMostSevereErrorLevel ().isGE (EErrorLevel.WARN))
        LOGGER.info ("  " + aErrorList.toString ());

      // Convert ebInterface to XML
      assertTrue (new MockEbi61Marshaller ().write (aEbInvoice,
                                                    new File (TARGET_FOLDER +
                                                              FilenameHelper.getWithoutPath (aRes.getPath ())))
                                            .isSuccess ());
    }
  }

  @Test
  public void testConvertPeppolInvoiceLaxBad ()
  {
    final ICommonsList <IReadableResource> aTestFiles = new CommonsArrayList <> ();
    for (final File aFile : new FileSystemIterator (new File (PATH_UBL + "invoice_bad")).withFilter (IFileFilter
                                                                                                                .filenameEndsWith (".xml")))
      if (!IGNORED_FILES.contains (aFile.getName ()))
        aTestFiles.add (new FileSystemResource (aFile));

    // For all Peppol test invoices
    for (final IReadableResource aRes : aTestFiles)
    {
      LOGGER.info (aRes.getPath ());
      assertTrue (aRes.exists ());

      // Read UBL
      final InvoiceType aUBLInvoice = UBL21Marshaller.invoice ().read (aRes);
      assertNotNull (aUBLInvoice);

      // Convert to ebInterface
      final ErrorList aErrorList = new ErrorList ();
      final Ebi61InvoiceType aEbInvoice = new InvoiceToEbInterface61Converter (Locale.GERMANY,
                                                                               Locale.GERMANY,
                                                                               new ToEbinterfaceSettings ()).convertToEbInterface (aUBLInvoice,
                                                                                                                                   aErrorList);
      assertNotNull (aEbInvoice);
      assertTrue (aRes.getPath () + ": " + aErrorList.toString (),
                  aErrorList.isNotEmpty () && aErrorList.getMostSevereErrorLevel ().isError ());

      // Convert ebInterface to XML
      final Document aDocEb = new MockEbi61Marshaller ().getAsDocument (aEbInvoice);
      assertNull (aRes.getPath () + ": " + aErrorList.toString (), aDocEb);
    }
  }

  @NonNull
  private static ICommonsList <String> _getTaxItemComments (@NonNull final Ebi61InvoiceType aEbiDoc)
  {
    final ICommonsList <String> ret = new CommonsArrayList <> ();
    for (final Ebi61TaxItemType aEbiTaxItem : aEbiDoc.getTax ().getTaxItem ())
      ret.add (aEbiTaxItem.getComment ());
    return ret;
  }

  @Test
  public void testTaxExemptionReason ()
  {
    final File aFile = new File ("src/test/resources/external/ebinterface/ebi61/ebinterface_6p1_sample_dokumentation.xml");
    final Ebi61InvoiceType aEbiDoc = new EbInterface61Marshaller ().read (aFile);
    assertNotNull (aEbiDoc);

    // To UBL - BT-120 is dropped for the tax category code "S" only
    final InvoiceType aUBLDoc = new EbInterface61ToInvoiceConverter (Locale.GERMANY, Locale.GERMANY).convertInvoice (
                                                                                                                     aEbiDoc);
    assertNotNull (aUBLDoc);

    // Back to ebInterface - BT-120 ends up in the VAT breakdown Comment again
    final ErrorList aErrorList = new ErrorList ();
    final Ebi61InvoiceType aEbiDoc2 = new InvoiceToEbInterface61Converter (Locale.GERMANY,
                                                                           Locale.GERMANY,
                                                                           new ToEbinterfaceSettings ()).convertToEbInterface (aUBLDoc,
                                                                                                                               aErrorList);
    assertNotNull (aEbiDoc2);
    assertTrue (aErrorList.toString (), aErrorList.containsNoError ());

    assertEquals (new CommonsArrayList <> (null,
                                                 "10% reduzierter Steuersatz",
                                                 "Abgabe - nicht steuerbar",
                                                 COMMENT_EXEMPT), _getTaxItemComments (aEbiDoc2));
  }

  @Test
  public void testBuyerReferenceAndEndpointID ()
  {
    // XRechnung test file with a BuyerReference (BT-10) but without OrderReference
    final InvoiceType aUBLDoc = UBL21Marshaller.invoice ().read (new File (PATH_UBL + "xrechnung/01.01a-INVOICE_ubl.xml"));
    assertNotNull (aUBLDoc);
    assertNull (aUBLDoc.getOrderReference ());

    final InvoiceToEbInterface61Converter aToEbi = new InvoiceToEbInterface61Converter (Locale.GERMANY,
                                                                                        Locale.GERMANY,
                                                                                        new ToEbinterfaceSettings ());
    ErrorList aErrorList = new ErrorList ();
    final Ebi61InvoiceType aEbiDoc = aToEbi.convertToEbInterface (aUBLDoc, aErrorList);
    assertNotNull (aEbiDoc);
    assertTrue (aErrorList.toString (), aErrorList.containsNoError ());

    // The buyer reference is used as order reference
    assertEquals ("04011000-12345-03", aEbiDoc.getInvoiceRecipient ().getOrderReference ().getOrderID ());
    // The EndpointID is kept as address identifier
    assertEquals ("EM", aEbiDoc.getBiller ().getAddress ().getAddressIdentifierAtIndex (0).getAddressIdentifierType ());
    assertEquals ("seller@email.de", aEbiDoc.getBiller ().getAddress ().getAddressIdentifierAtIndex (0).getValue ());

    // Back to UBL - the address identifiers become the EndpointIDs again
    final InvoiceType aUBLDoc2 = new EbInterface61ToInvoiceConverter (Locale.GERMANY, Locale.GERMANY).convertInvoice (aEbiDoc);
    assertNotNull (aUBLDoc2);
    final IErrorList aUBLErrors = UBL21Marshaller.invoice ().validate (aUBLDoc2);
    assertTrue (aUBLErrors.getAllErrors ().toString (), aUBLErrors.containsNoError ());

    final PartyType aSeller = aUBLDoc2.getAccountingSupplierParty ().getParty ();
    assertEquals ("seller@email.de", aSeller.getEndpointIDValue ());
    assertEquals ("EM", aSeller.getEndpointID ().getSchemeID ());
    assertNull (aSeller.getPostalAddress ().getID ());

    final PartyType aBuyer = aUBLDoc2.getAccountingCustomerParty ().getParty ();
    assertEquals ("buyer@info.de", aBuyer.getEndpointIDValue ());
    assertEquals ("EM", aBuyer.getEndpointID ().getSchemeID ());
    assertNull (aBuyer.getPostalAddress ().getID ());

    assertEquals ("04011000-12345-03", aUBLDoc2.getOrderReference ().getIDValue ());

    // An existing order reference has precedence over the buyer reference
    final OrderReferenceType aUBLOrderReference = new OrderReferenceType ();
    aUBLOrderReference.setID ("OR-1");
    aUBLDoc.setOrderReference (aUBLOrderReference);
    aErrorList = new ErrorList ();
    final Ebi61InvoiceType aEbiDoc3 = aToEbi.convertToEbInterface (aUBLDoc, aErrorList);
    assertNotNull (aEbiDoc3);
    assertEquals ("OR-1", aEbiDoc3.getInvoiceRecipient ().getOrderReference ().getOrderID ());
    assertTrue (aErrorList.toString (), aErrorList.hasEntryForField ("BuyerReference"));
  }

  @Test
  public void testLineInvoicePeriod ()
  {
    // XRechnung test file with an InvoicePeriod (BG-26) on the first line only
    final InvoiceType aUBLDoc = UBL21Marshaller.invoice ().read (new File (PATH_UBL + "xrechnung/01.01a-INVOICE_ubl.xml"));
    assertNotNull (aUBLDoc);

    final ErrorList aErrorList = new ErrorList ();
    final Ebi61InvoiceType aEbiDoc = new InvoiceToEbInterface61Converter (Locale.GERMANY,
                                                                          Locale.GERMANY,
                                                                          new ToEbinterfaceSettings ()).convertToEbInterface (aUBLDoc,
                                                                                                                              aErrorList);
    assertNotNull (aEbiDoc);
    assertTrue (aErrorList.toString (), aErrorList.containsNoError ());

    // The line period becomes the delivery period of the line
    final Ebi61ListLineItemType aEbiLine1 = aEbiDoc.getDetails ().getItemListAtIndex (0).getListLineItemAtIndex (0);
    assertNotNull (aEbiLine1.getDelivery ());
    assertNull (aEbiLine1.getDelivery ().getDate ());
    assertEquals (LocalDate.of (2016, 1, 1), aEbiLine1.getDelivery ().getPeriod ().getFromDateLocal ());
    assertEquals (LocalDate.of (2016, 12, 31), aEbiLine1.getDelivery ().getPeriod ().getToDateLocal ());
    assertNull (aEbiDoc.getDetails ().getItemListAtIndex (0).getListLineItemAtIndex (1).getDelivery ());

    // Back to UBL - the delivery period of the line is the line period again
    final InvoiceType aUBLDoc2 = new EbInterface61ToInvoiceConverter (Locale.GERMANY, Locale.GERMANY).convertInvoice (aEbiDoc);
    assertNotNull (aUBLDoc2);
    final IErrorList aUBLErrors = UBL21Marshaller.invoice ().validate (aUBLDoc2);
    assertTrue (aUBLErrors.getAllErrors ().toString (), aUBLErrors.containsNoError ());

    final InvoiceLineType aUBLLine1 = aUBLDoc2.getInvoiceLineAtIndex (0);
    assertEquals (1, aUBLLine1.getInvoicePeriodCount ());
    assertEquals (LocalDate.of (2016, 1, 1), aUBLLine1.getInvoicePeriodAtIndex (0).getStartDateValueLocal ());
    assertEquals (LocalDate.of (2016, 12, 31), aUBLLine1.getInvoicePeriodAtIndex (0).getEndDateValueLocal ());
    assertEquals (0, aUBLDoc2.getInvoiceLineAtIndex (1).getInvoicePeriodCount ());
  }
}
