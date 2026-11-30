/*
 * Copyright (C) 2026 Alonso del Arte
 *
 * This program is free software: you can redistribute it and/or modify it under 
 * the terms of the GNU General Public License as published by the Free Software 
 * Foundation, either version 3 of the License, or (at your option) any later 
 * version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT 
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS 
 * FOR A PARTICULAR PURPOSE. See the GNU General Public License for more 
 * details.
 *
 * You should have received a copy of the GNU General Public License along with 
 * this program. If not, see <http://www.gnu.org/licenses/>.
 */
package demo;

import currency.CurrencyChooser;
import currency.CurrencyPair;
import currency.MoneyAmount;
import currency.conversions.ConversionRateQuote;
import currency.conversions.CurrencyConverter;
import currency.conversions.ExchangeRateProvider;
import currency.conversions.HardCodedRateProvider;
import currency.conversions.MockExchangeRateProvider;
import currency.conversions.MockExchangeRateProviderNGTest;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Currency;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

import static org.testframe.api.Asserters.assertContainsSame;
import static org.testframe.api.Asserters.assertContainsSameOrder;
import static org.testframe.api.Asserters.assertThrows;
import static org.testframe.api.Asserters.assertZero;

import static org.testng.Assert.*;
import org.testng.annotations.Test;

import ui.CurrencyWrapper;

/**
 * Tests of the CurrencyConverterGUI class.
 * @author Alonso del Arte
 */
public class CurrencyConverterGUINGTest implements ItemListener {
    
    private static final Currency DOLLARS = Currency.getInstance(Locale.US);
    
    private static final Currency EUROS = Currency.getInstance("EUR");
    
    private static final ConversionRateQuote[] MOCK_QUOTES 
            = MockExchangeRateProviderNGTest.inventQuotes();
    
    private static final ExchangeRateProvider HARD_CODED_RATE_PROVIDER 
            = new HardCodedRateProvider();
    
    private static final ExchangeRateProvider MOCK_RATE_PROVIDER 
            = new MockExchangeRateProvider(MOCK_QUOTES);
    
    private static final CurrencyConverter MOCK_CONVERTER 
            = new CurrencyConverter(MOCK_RATE_PROVIDER);
    
    private static final Set<Currency> ALLOWED_CURRENCIES 
            = MOCK_CONVERTER.getProvider().supportedCurrencies();
    
    private static final Comparator<CurrencyWrapper> LETTER_CODE_COMPARATOR 
            = (CurrencyWrapper a, CurrencyWrapper b) 
                    -> a.getWrappedCurrency().getCurrencyCode()
                            .compareTo(b.getWrappedCurrency()
                                    .getCurrencyCode());
    
    private static int preActivationCallCount = 0;
    
    private int itemChangeCallCounter = 0;
    
    private static String oneUnitAmountString(Currency currency) {
        int fractionDigits = currency.getDefaultFractionDigits();
        if (fractionDigits == 0) {
            return "1";
        }
        int length = 2 + fractionDigits;
        char[] a = new char[length];
        Arrays.fill(a, '0');
        a[0] = '1';
        a[1] = '.';
        return new String(a);
    }
    
    @Override
    public void itemStateChanged(ItemEvent ie) {
        this.itemChangeCallCounter += ie.getStateChange();
        Currency item = (Currency) ie.getItem();
        System.out.println("Affected item is " + item.getDisplayName() + " (" 
                + item.getCurrencyCode() + ")");
    }
    
    @Test
    public void testConstantDefaultPair() {
        Currency from = Currency.getInstance(Locale.US);
        Currency to = Currency.getInstance("EUR");
        CurrencyPair expected = new CurrencyPair(from, to);
        CurrencyPair actual = CurrencyConverterGUI.DEFAULT_PAIR;
        assertEquals(actual, expected);
    }
    
    @Test
    public void testGetPairInitial() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair expected = new CurrencyPair(from, to);
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(expected, MOCK_CONVERTER);
        CurrencyPair actual = instance.getPair();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testGetPair() {
        System.out.println("getPair");
        Currency origFrom = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency origTo = CurrencyChooser.chooseCurrencyOtherThan(origFrom, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(origFrom, origTo);
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(currencies, MOCK_CONVERTER);
        Set<Currency> set = new HashSet<>(ALLOWED_CURRENCIES);
        set.remove(origFrom);
        set.remove(origTo);
        Currency from = CurrencyChooser.chooseCurrency(set);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, set);
        instance.activate();
        instance.fromCurrencies.setSelectedItem(new CurrencyWrapper(from));
        instance.toCurrencies.setSelectedItem(new CurrencyWrapper(to));
        CurrencyPair expected = new CurrencyPair(from, to);
        CurrencyPair actual = instance.getPair();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testGetPairAuxConstructorInstance() {
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(MOCK_CONVERTER);
        Set<Currency> set = new HashSet<>(ALLOWED_CURRENCIES);
        Currency from = CurrencyChooser.chooseCurrency(set);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, set);
        instance.activate();
        instance.fromCurrencies.setSelectedItem(new CurrencyWrapper(from));
        instance.toCurrencies.setSelectedItem(new CurrencyWrapper(to));
        CurrencyPair expected = new CurrencyPair(from, to);
        CurrencyPair actual = instance.getPair();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testGetPairZeroParamConstructorInstance() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        Set<Currency> set = new HardCodedRateProvider().supportedCurrencies();
        Currency from = CurrencyChooser.chooseCurrency(set);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, set);
        instance.activate();
        instance.fromCurrencies.setSelectedItem(new CurrencyWrapper(from));
        instance.toCurrencies.setSelectedItem(new CurrencyWrapper(to));
        CurrencyPair expected = new CurrencyPair(from, to);
        CurrencyPair actual = instance.getPair();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testGetProviderZeroParamConstructor() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        ExchangeRateProvider provider = instance.getProvider();
        Class expected = HardCodedRateProvider.class;
        Class actual = provider.getClass();
        String message = "Rate provider should be an instance of " 
                + expected.getName();
        assertEquals(actual, expected, message);
    }
    
    @Test
    public void testGetProviderAuxConstructor() {
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        ExchangeRateProvider expected 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(expected);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        ExchangeRateProvider actual = instance.getProvider();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testGetProvider() {
        System.out.println("getProvider");
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        CurrencyPair currencies = rateQuotes[0].getCurrencies();
        ExchangeRateProvider expected 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(expected);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        ExchangeRateProvider actual = instance.getProvider();
        assertEquals(actual, expected);
    }
    
    private static String defaultCloseOperationLabel(int code) {
        return switch (code) {
            case WindowConstants.DO_NOTHING_ON_CLOSE -> "DO NOTHING ON CLOSE";
            case WindowConstants.HIDE_ON_CLOSE -> "HIDE ON CLOSE";
            case WindowConstants.DISPOSE_ON_CLOSE -> "DISPOSE ON CLOSE";
            case WindowConstants.EXIT_ON_CLOSE -> "EXIT ON CLOSE";
            default -> "UNRECOGNIZED OPERATION CODE " + code;
        };
    }
    
    @Test
    public void testDefaultCloseOperation() {
        JFrame instance = new CurrencyConverterGUI(MOCK_CONVERTER);
        int expected = WindowConstants.EXIT_ON_CLOSE;
        int actual = instance.getDefaultCloseOperation();
        String message = "Expected " + defaultCloseOperationLabel(expected) 
                + ", got " + defaultCloseOperationLabel(actual);
        assertEquals(actual, expected, message);
    }
    
    @Test
    public void testDefaultCloseOperationAuxConstructor() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(from, to);
        JFrame instance = new CurrencyConverterGUI(currencies, MOCK_CONVERTER);
        int expected = WindowConstants.EXIT_ON_CLOSE;
        int actual = instance.getDefaultCloseOperation();
        String message = "Expected " + defaultCloseOperationLabel(expected) 
                + ", got " + defaultCloseOperationLabel(actual);
        assertEquals(actual, expected, message);
    }
    
    private static List<CurrencyWrapper> 
            listItems(JComboBox<CurrencyWrapper> comboBox) {
        int initialCapacity = comboBox.getItemCount();
        List<CurrencyWrapper> list = new ArrayList<>(initialCapacity);
        for (int index = 0; index < initialCapacity; index++) {
            list.add(comboBox.getItemAt(index));
        }
        return list;
    }
    
    @Test
    public void testFromCurrenciesAreSortedAlphabeticallyByISO4217LetterCode() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(from, to);
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(currencies, MOCK_CONVERTER);
        JComboBox comboBox = instance.fromCurrencies;
        List<CurrencyWrapper> actual = listItems(comboBox);
        List<CurrencyWrapper> expected = new ArrayList<>(actual);
        expected.sort(LETTER_CODE_COMPARATOR);
        String msg = "From currencies should be sorted by 3-letter codes";
        assertContainsSameOrder(expected, actual, msg);
    }
    
    @Test
    public void testToCurrenciesAreSortedAlphabeticallyByISO4217LetterCode() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(from, to);
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(currencies, MOCK_CONVERTER);
        JComboBox comboBox = instance.toCurrencies;
        List<CurrencyWrapper> actual = listItems(comboBox);
        List<CurrencyWrapper> expected = new ArrayList<>(actual);
        expected.sort(LETTER_CODE_COMPARATOR);
        String msg = "From currencies should be sorted by 3-letter codes";
        assertContainsSameOrder(expected, actual, msg);
    }
    
    @Test
    public void testFromCurrenciesAreLimitedByRateProvider() {
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        ConversionRateQuote firstQuote = rateQuotes[0];
        CurrencyPair currencies = firstQuote.getCurrencies();
        ExchangeRateProvider rateProvider 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(rateProvider);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        Set<CurrencyWrapper> expected = rateProvider.supportedCurrencies()
                .stream().map(currency -> new CurrencyWrapper(currency))
                .collect(Collectors.toSet());
        Set<CurrencyWrapper> actual 
                = new HashSet<>(listItems(instance.fromCurrencies));
        assertContainsSame(expected, actual);
    }
    
    @Test
    public void testToCurrenciesAreLimitedByRateProvider() {
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        ConversionRateQuote firstQuote = rateQuotes[0];
        CurrencyPair currencies = firstQuote.getCurrencies();
        ExchangeRateProvider rateProvider 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(rateProvider);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        Set<CurrencyWrapper> expected = rateProvider.supportedCurrencies()
                .stream().map(currency -> new CurrencyWrapper(currency))
                .collect(Collectors.toSet());
        Set<CurrencyWrapper> actual 
                = new HashSet<>(listItems(instance.toCurrencies));
        assertContainsSame(expected, actual);
    }
    
    @Test
    public void testFromCurrenciesAreLimitedByRateProviderAuxConstructor() {
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        ExchangeRateProvider rateProvider 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(rateProvider);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        Set<CurrencyWrapper> expected = rateProvider.supportedCurrencies()
                .stream().map(currency -> new CurrencyWrapper(currency))
                .collect(Collectors.toSet());
        Set<CurrencyWrapper> actual 
                = new HashSet<>(listItems(instance.fromCurrencies));
        assertContainsSame(expected, actual);
    }
    
    @Test
    public void testToCurrenciesAreLimitedByRateProviderAuxConstructor() {
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        ExchangeRateProvider rateProvider 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(rateProvider);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        Set<CurrencyWrapper> expected = rateProvider.supportedCurrencies()
                .stream().map(currency -> new CurrencyWrapper(currency))
                .collect(Collectors.toSet());
        Set<CurrencyWrapper> actual 
                = new HashSet<>(listItems(instance.toCurrencies));
        assertContainsSame(expected, actual);
    }
    
    @Test
    public void testInitialFromToCurrenciesAreInitiallySelectedInDropdowns() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair expected = new CurrencyPair(from, to);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(expected, 
                MOCK_CONVERTER);
        Currency selFrom 
                = ((CurrencyWrapper) instance.fromCurrencies.getSelectedItem())
                        .getWrappedCurrency();
        Currency selTo 
                = ((CurrencyWrapper) instance.toCurrencies.getSelectedItem())
                        .getWrappedCurrency();
        CurrencyPair actual = new CurrencyPair(selFrom, selTo);
        assertEquals(actual, expected);
    }
    
    @Test
    public void testNotVisibleBeforeActivationZeroParamConstructor() {
        JFrame instance = new CurrencyConverterGUI();
        boolean visible = instance.isVisible();
        assert !visible : "Converter shouldn't be visible before activation";
    }
        
    @Test
    public void testNotVisibleBeforeActivationAuxConstructor() {
        JFrame instance = new CurrencyConverterGUI(MOCK_CONVERTER);
        boolean visible = instance.isVisible();
        assert !visible : "Converter shouldn't be visible before activation";
    }
        
    @Test
    public void testNotVisibleBeforeActivation() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair expected = new CurrencyPair(from, to);
        JFrame instance = new CurrencyConverterGUI(expected, 
                MOCK_CONVERTER);
        boolean visible = instance.isVisible();
        assert !visible : "Converter shouldn't be visible before activation";
    }
        
    @Test
    public void testVisibleAfterActivationZeroParamConstructor() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        instance.activate();
        boolean visible = instance.isVisible();
        assert visible : "Converter should be visible after activation";
    }
    
    @Test
    public void testVisibleAfterActivationAuxConstructor() {
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(MOCK_CONVERTER);
        instance.activate();
        boolean visible = instance.isVisible();
        assert visible : "Converter should be visible after activation";
    }
    
    @Test
    public void testVisibleAfterActivation() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(from, to);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                MOCK_CONVERTER);
        instance.activate();
        boolean visible = instance.isVisible();
        assert visible : "Converter should be visible after activation";
    }
    
    @Test
    public void testNoItemListenersBeforeActivation() {
        Currency origFrom = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency origTo = CurrencyChooser.chooseCurrencyOtherThan(origFrom, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(origFrom, origTo);
        CurrencyConverterGUI instance 
                = new CurrencyConverterGUI(currencies, MOCK_CONVERTER) {
                    
                    @Override
                    public void itemStateChanged(ItemEvent ie) {
                        preActivationCallCount++;
                        super.itemStateChanged(ie);
                    }
                
                };
        Set<Currency> set = new HashSet<>(ALLOWED_CURRENCIES);
        Currency from = CurrencyChooser.chooseCurrency(set);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, set);
        instance.fromCurrencies.setSelectedItem(new CurrencyWrapper(from));
        instance.toCurrencies.setSelectedItem(new CurrencyWrapper(to));
        String msg = "Item event should occur zero times before activation";
        assertZero(preActivationCallCount, msg);
    }
    
    @Test
    public void testZeroParamConstructorSetsDefaultPair() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        CurrencyPair expected = CurrencyConverterGUI.DEFAULT_PAIR;
        CurrencyPair actual = instance.getPair();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testAuxConstructorSetsDefaultPair() {
        ConversionRateQuote[] rateQuotes 
                = MockExchangeRateProviderNGTest.inventQuotes();
        ExchangeRateProvider rateProvider 
                = new MockExchangeRateProvider(rateQuotes);
        CurrencyConverter converter = new CurrencyConverter(rateProvider);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        CurrencyPair expected = CurrencyConverterGUI.DEFAULT_PAIR;
        CurrencyPair actual = instance.getPair();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testZeroParamConstructorSetsInitialFromAmountField() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        String expected = oneUnitAmountString(DOLLARS);
        String actual = instance.numberFieldFrom.getText();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testAuxConstructorSetsInitialFromAmountField() {
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        String expected = oneUnitAmountString(DOLLARS);
        String actual = instance.numberFieldFrom.getText();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testMainConstructorSetsInitialFromAmountField() {
        Predicate<Currency> predicate 
                = cur -> cur.getDefaultFractionDigits() != 2;
        Currency from = CurrencyChooser.chooseCurrency(predicate);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from);
        CurrencyPair currencies = new CurrencyPair(from, to);
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        String expected = oneUnitAmountString(from);
        String actual = instance.numberFieldFrom.getText();
        String message = "Putting one unit of " + from.getDisplayName() + " (" 
                + from.getSymbol() + ") in From field";
        assertEquals(actual, expected, message);
    }
        
    @Test
    public void testZeroParamConstructorSetsInitialToAmountField() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        CurrencyConverter converter 
                = new CurrencyConverter(new HardCodedRateProvider());
        MoneyAmount source = new MoneyAmount(1, DOLLARS);
        MoneyAmount converted = converter.convert(source, EUROS);
        String expected = converted.toString().replace(EUROS.getSymbol(), "");
        String actual = instance.numberFieldTo.getText();
        String message = "To field should show conversion of " 
                + source.toString() + " to " + EUROS.getDisplayName() + " (" 
                + EUROS.getCurrencyCode() 
                + ") through hard-coded rate provider";
        assertEquals(actual, expected, message);
    }
    
    @Test
    public void testAuxConstructorSetsInitialToAmountField() {
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        MoneyAmount source = new MoneyAmount(1, DOLLARS);
        MoneyAmount converted = converter.convert(source, EUROS);
        String expected = converted.toString().replace(EUROS.getSymbol(), "");
        String actual = instance.numberFieldTo.getText();
        String message = "To field should show conversion of " 
                + source.toString() + " to " + EUROS.getDisplayName() + " (" 
                + EUROS.getCurrencyCode() + ") through mock rate provider";
        assertEquals(actual, expected, message);
    }
    
    @Test
    public void testMainConstructorSetsInitialToAmountField() {
        Set<Currency> set = MOCK_RATE_PROVIDER.supportedCurrencies();
        Currency currency = CurrencyChooser.chooseCurrency(set);
        Currency target = CurrencyChooser.chooseCurrencyOtherThan(currency, 
                set);
        CurrencyPair currencies = new CurrencyPair(currency, target);
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        MoneyAmount source = new MoneyAmount(1, currency);
        MoneyAmount converted = converter.convert(source, target);
        String expected = converted.toString().replace(target.getSymbol(), "");
        String actual = instance.numberFieldTo.getText();
        String message = "To field should show conversion of " 
                + source.toString() + " to " + target.getDisplayName() + " (" 
                + target.getCurrencyCode() + ") through mock rate provider";
        assertEquals(actual, expected, message);
    }
        
    @Test
    public void testZeroParamConstructorSetsInitialFromAmountReadout() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        MoneyAmount amount = new MoneyAmount(1, DOLLARS);
        String expected = amount.toString();
        String actual = instance.fromReadout.getText();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testAuxConstructorSetsInitialFromAmountReadout() {
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        MoneyAmount amount = new MoneyAmount(1, DOLLARS);
        String expected = amount.toString();
        String actual = instance.fromReadout.getText();
        assertEquals(actual, expected);
    }
    
    @Test
    public void testMainConstructorSetsInitialFromAmountReadout() {
        Predicate<Currency> predicate 
                = cur -> cur.getDefaultFractionDigits() != 2;
        Currency from = CurrencyChooser.chooseCurrency(predicate);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from);
        CurrencyPair currencies = new CurrencyPair(from, to);
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        MoneyAmount amount = new MoneyAmount(1, from);
        String expected = amount.toString();
        String actual = instance.fromReadout.getText();
        String message = "Putting one unit of " + from.getDisplayName() + " (" 
                + from.getSymbol() + ") in From field";
        assertEquals(actual, expected, message);
    }
        
    @Test
    public void testZeroParamConstructorSetsInitialToAmountReadout() {
        CurrencyConverterGUI instance = new CurrencyConverterGUI();
        MoneyAmount amount = new MoneyAmount(1, EUROS);
        double rate = HARD_CODED_RATE_PROVIDER.getRate(DOLLARS, EUROS);
        MoneyAmount converted = amount.times(rate);
        String expected = converted.toString();
        String actual = instance.toReadout.getText();
        assertEquals(actual, expected);
    }
        
    @Test
    public void testAuxConstructorSetsInitialToAmountReadout() {
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(converter);
        MoneyAmount amount = new MoneyAmount(1, DOLLARS);
        MoneyAmount converted = converter.convert(amount, EUROS);
        String expected = converted.toString();
        String actual = instance.toReadout.getText();
        assertEquals(actual, expected);
    }
        
    @Test
    public void testMainConstructorSetsInitialToAmountReadout() {
        Predicate<Currency> predicate 
                = cur -> cur.getDefaultFractionDigits() != 2;
        Currency from = CurrencyChooser.chooseCurrency(predicate);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from);
        CurrencyPair currencies = new CurrencyPair(from, to);
        CurrencyConverter converter = new CurrencyConverter(MOCK_RATE_PROVIDER);
        CurrencyConverterGUI instance = new CurrencyConverterGUI(currencies, 
                converter);
        MoneyAmount amount = new MoneyAmount(1, from);
        MoneyAmount converted = converter.convert(amount, to);
        String expected = converted.toString();
        String actual = instance.toReadout.getText();
        String message = "Converting one unit of " + from.getDisplayName() + " (" 
                + from.getSymbol() + ") in From field to " + to.getDisplayName() 
                + " (" + to.getCurrencyCode() + ")";
        assertEquals(actual, expected, message);
    }
            
    @Test
    public void testConstructorRejectsNullCurrencies() {
        String msg = "Null currency pair is not valid";
        Throwable t = assertThrows(() -> {
            JFrame instance = new CurrencyConverterGUI(null, MOCK_CONVERTER);
            System.out.println(msg + ", not created instance " 
                    + instance.toString());
        }, NullPointerException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testConstructorRejectsFromPseudocurrency() {
        Currency from = CurrencyChooser.choosePseudocurrency();
        Currency to = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(from, to);
        String fromCurrCode = from.getCurrencyCode();
        String toCurrCode = to.getCurrencyCode();
        String msg = "Choosing " + from.getDisplayName() + " (" 
                + fromCurrCode + ") for conversion to " + to.getDisplayName() 
                + " (" + toCurrCode + ") should cause an exception";
        Throwable t = assertThrows(() -> {
            JFrame instance = new CurrencyConverterGUI(currencies, 
                    MOCK_CONVERTER);
            System.out.println(msg + ", not created instance " 
                    + instance.toString());
        }, IllegalArgumentException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        String containsMsg = "Exception message should contain currency codes " 
                + fromCurrCode + " and " + toCurrCode;
        assert excMsg.contains(fromCurrCode) : containsMsg;
        assert excMsg.contains(toCurrCode) : containsMsg;
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testConstructorRejectsToPseudocurrency() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.choosePseudocurrency();
        CurrencyPair currencies = new CurrencyPair(from, to);
        String fromCurrCode = from.getCurrencyCode();
        String toCurrCode = to.getCurrencyCode();
        String msg = "Choosing " + from.getDisplayName() + " (" 
                + fromCurrCode + ") for conversion to " + to.getDisplayName() 
                + " (" + toCurrCode + ") should cause an exception";
        Throwable t = assertThrows(() -> {
            JFrame instance = new CurrencyConverterGUI(currencies, 
                    MOCK_CONVERTER);
            System.out.println(msg + ", not created instance " 
                    + instance.toString());
        }, IllegalArgumentException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        String containsMsg = "Exception message should contain currency codes " 
                + fromCurrCode + " and " + toCurrCode;
        assert excMsg.contains(fromCurrCode) : containsMsg;
        assert excMsg.contains(toCurrCode) : containsMsg;
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testAuxConstructorRejectsNullConverter() {
        String msg = "Null converter should cause exception";
        Throwable t = assertThrows(() -> {
            JFrame instance = new CurrencyConverterGUI(null);
            System.out.println(msg + ", not created instance " 
                    + instance.toString());
        }, NullPointerException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
    @Test
    public void testConstructorRejectsNullConverter() {
        Currency from = CurrencyChooser.chooseCurrency(ALLOWED_CURRENCIES);
        Currency to = CurrencyChooser.chooseCurrencyOtherThan(from, 
                ALLOWED_CURRENCIES);
        CurrencyPair currencies = new CurrencyPair(from, to);
        String msg = "Pair " + currencies.toString() 
                + " with null converter should cause exception";
        Throwable t = assertThrows(() -> {
            JFrame instance = new CurrencyConverterGUI(currencies, null);
            System.out.println(msg + ", not created instance " 
                    + instance.toString());
        }, NullPointerException.class, msg);
        String excMsg = t.getMessage();
        assert excMsg != null : "Exception message should not be null";
        assert !excMsg.isBlank() : "Exception message should not be blank";
        System.out.println("\"" + excMsg + "\"");
    }
    
}
