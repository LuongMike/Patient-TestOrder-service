package com.team4.patientservice.dto.request;

import com.team4.patientservice.model.Gender;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequest {

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @Email(message = "Email không đúng định dạng")
    @NotBlank(message = "Email là bắt buộc")
    private String email;

    @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?((3[2-9])|(5[689])|(7[06-9])|(8[1-689])|(9[0-46-9]))(\\d)(\\s|\\.)?(\\d{3})(\\s|\\.)?(\\d{3})$",
            message = "Số điện thoại không hợp lệ")
    private String phoneNumber;

    @NotBlank(message = "CCCD/CMND là bắt buộc")
    private String identifyNumber;
    private Gender gender;

    @Min(value = 0, message = "Tuổi không hợp lệ")
    private Integer age;
    private String address;

    @Past(message = "Ngày sinh phải ở trong quá khứ")
    private LocalDate dateOfBirth;

    // Regex: Tối thiểu 8 ký tự, ít nhất 1 chữ cái và 1 số
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$",
            message = "Mật khẩu phải tối thiểu 8 ký tự, bao gồm cả chữ và số")
    private String password;
    private String confirmPassword;
    private String roleName;


}
