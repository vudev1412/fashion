package vn.fashion.backend_service.service;

import vn.fashion.backend_service.model.request.AddressRequest;
import vn.fashion.backend_service.model.response.AddressResponse;

import java.util.List;

public interface AddressService {
    AddressResponse createAddress(Long userId, AddressRequest request);
    List<AddressResponse> getAddressesByUser(Long userId);

    AddressResponse getAddressById(Long id);

    AddressResponse updateAddress(Long id, AddressRequest request);

    void deleteAddress(Long id);
}
