package use_case.log_expense;

import use_case.exchange_rate.ExchangeRateUnavailableException;

/**
 * The exchange-rate access that the Log Expense use case needs: converting a foreign-currency
 * expense into the trip's home currency. Declared here so {@link LogExpenseInteractor} depends only
 * on an interface in its own use case.
 */
public interface LogExpenseExchangeRateDataAccessInterface {

  /**
   * Returns how many units of {@code toCurrency} one unit of {@code fromCurrency} buys today.
   *
   * @param fromCurrency ISO 4217 code to convert from
   * @param toCurrency ISO 4217 code to convert to
   * @return the exchange rate
   * @throws ExchangeRateUnavailableException if the rate cannot be retrieved
   */
  double getRate(String fromCurrency, String toCurrency) throws ExchangeRateUnavailableException;
}
