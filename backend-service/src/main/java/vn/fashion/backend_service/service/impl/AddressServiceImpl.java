package vn.fashion.backend_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.fashion.backend_service.model.Address;
import vn.fashion.backend_service.model.User;
import vn.fashion.backend_service.model.request.AddressRequest;
import vn.fashion.backend_service.model.response.AddressResponse;
import vn.fashion.backend_service.repository.AddressRepository;
import vn.fashion.backend_service.repository.UserRepository;
import vn.fashion.backend_service.service.AddressService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    public AddressResponse createAddress(Long userId, AddressRequest request) {

        // 1. Check user tồn tại
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Nếu là default → reset tất cả address khác
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.findByUserId(userId)
                    .forEach(addr -> {
                        addr.setIsDefault(false);
                        addressRepository.save(addr);
                    });
        }

        // 3. Create address
        Address address = new Address();
        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setProvince(request.getProvince());
        address.setDistrict(request.getDistrict());
        address.setWard(request.getWard());
        address.setStreetAddress(request.getStreetAddress());
        address.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : false);
        address.setUser(user);

        Address saved = addressRepository.save(address);

        // 4. map response
        return AddressResponse.builder()
                .id(saved.getId())
                .receiverName(saved.getReceiverName())
                .receiverPhone(saved.getReceiverPhone())
                .province(saved.getProvince())
                .district(saved.getDistrict())
                .ward(saved.getWard())
                .streetAddress(saved.getStreetAddress())
                .isDefault(saved.getIsDefault())
                .build();
    }

    @Override
    public List<AddressResponse> getAddressesByUser(Long userId) {
        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AddressResponse getAddressById(Long id) {
        Address address = getAddressEntity(id);
        return mapToResponse(address);
    }

    @Override
    public AddressResponse updateAddress(Long id, AddressRequest request) {
        Address address = getAddressEntity(id);

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            resetDefault(address.getUser().getId());
        }

        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setProvince(request.getProvince());
        address.setDistrict(request.getDistrict());
        address.setWard(request.getWard());
        address.setStreetAddress(request.getStreetAddress());
        address.setIsDefault(request.getIsDefault());

        return mapToResponse(addressRepository.save(address));
    }

    @Override
    public void deleteAddress(Long id) {
        Address address = getAddressEntity(id);
        addressRepository.delete(address);
    }

    // ================= HELPER =================

    private Address getAddressEntity(Long id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
    }

    private void resetDefault(Long userId) {
        addressRepository.findByUserId(userId)
                .forEach(addr -> {
                    addr.setIsDefault(false);
                    addressRepository.save(addr);
                });
    }

    private Address mapToEntity(AddressRequest request) {
        Address address = new Address();
        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setProvince(request.getProvince());
        address.setDistrict(request.getDistrict());
        address.setWard(request.getWard());
        address.setStreetAddress(request.getStreetAddress());
        address.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : false);
        return address;
    }

    private AddressResponse mapToResponse(Address address) {
        return AddressResponse.builder()
                .id(address.getId())
                .receiverName(address.getReceiverName())
                .receiverPhone(address.getReceiverPhone())
                .province(address.getProvince())
                .district(address.getDistrict())
                .ward(address.getWard())
                .streetAddress(address.getStreetAddress())
                .isDefault(address.getIsDefault())
                .build();
    }
}
