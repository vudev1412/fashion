package vn.fashion.backend_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fashion.backend_service.model.request.AddressRequest;
import vn.fashion.backend_service.model.response.AddressResponse;
import vn.fashion.backend_service.service.AddressService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping("/{id}/addresses")
    public ResponseEntity<AddressResponse> createAddress(@Valid
            @PathVariable Long id,
            @RequestBody AddressRequest request) {

        AddressResponse response = addressService.createAddress(id, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET LIST
    @GetMapping("/api/users/{userId}/addresses")
    public ResponseEntity<List<AddressResponse>> getByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(addressService.getAddressesByUser(userId));
    }

    // GET DETAIL
    @GetMapping("/api/addresses/{id}")
    public ResponseEntity<AddressResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(addressService.getAddressById(id));
    }

    // UPDATE
    @PutMapping("/api/addresses/{id}")
    public ResponseEntity<AddressResponse> update(
            @PathVariable Long id,
            @RequestBody AddressRequest request) {

        return ResponseEntity.ok(addressService.updateAddress(id, request));
    }

    // DELETE
    @DeleteMapping("/api/addresses/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        addressService.deleteAddress(id);
        return ResponseEntity.noContent().build();
    }
}
