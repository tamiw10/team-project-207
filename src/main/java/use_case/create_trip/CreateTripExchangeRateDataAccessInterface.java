package use_case.create_trip;

import java.util.List;
import use_case.exchange_rate.ExchangeRateUnavailableException;

/**
 * The exchange-rate access that the Create Trip use case needs: the list of currencies a trip can
 * use as its home currency. Declared here so {@link CreateTripInteractor} depends only on an
 * interface in its own use case.
 */
public interface CreateTripExchangeRateDataAccessInterface {

  /**
   * Returns the currency codes that rates are available for, sorted alphabetically.
   *
   * @return supported ISO 4217 codes
   * @throws ExchangeRateUnavailableException if the list cannot be retrieved
   */
  List<String> getSupportedCurrencies() throws ExchangeRateUnavailableException;
}
