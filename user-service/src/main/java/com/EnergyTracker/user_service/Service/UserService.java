package com.EnergyTracker.user_service.Service;

import com.EnergyTracker.user_service.DTO.UserDto;
import com.EnergyTracker.user_service.Entity.User;
import com.EnergyTracker.user_service.Exception.UserNotFoundException;
import com.EnergyTracker.user_service.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserDto createUser(UserDto userDto) {

        final User createdUser = User.builder()
                .name(userDto.getName())
                .surname(userDto.getSurname())
                .email(userDto.getEmail())
                .address(userDto.getAddress())
                .alerting(userDto.isAlerting())
                .energyAlertingThreshold(userDto.getEnergyAlertingThreshold())
                .build();

        User savedUser = userRepository.save(createdUser);

        return toDto(savedUser);
    }

    private UserDto toDto(User savedUser) {

        return UserDto.builder()
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .surname(savedUser.getSurname())
                .address(savedUser.getAddress())
                .alerting(savedUser.isAlerting())
                .energyAlertingThreshold(savedUser.getEnergyAlertingThreshold())
                .build();
    }

    public UserDto getUserById(Long id) {


        return userRepository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    public void updateUser(Long id, UserDto userDto) {

        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + id)
        );

        user.setName(userDto.getName());
        user.setSurname(userDto.getSurname());
        user.setEmail(userDto.getEmail());
        user.setAddress(userDto.getAddress());
        user.setAlerting(userDto.isAlerting());
        user.setEnergyAlertingThreshold(userDto.getEnergyAlertingThreshold());
        userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("User not found with id: " + id)
        );
        userRepository.delete(user);
    }
}
