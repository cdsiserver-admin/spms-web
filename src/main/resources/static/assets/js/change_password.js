
$(document).ready(function(){
	
	confirmPasswordMatch();
	changepass();
	
});


function confirmPasswordMatch(){
	
	$("#newPassword, #confirmNewPassword").keyup( function(){
		
		var password = $("#newPassword").val();
		var confirmPassword = $("#confirmNewPassword").val();
		
		if(password == "" && confirmPassword == ""){
			$("#message").empty();
			$("#submit").prop("disabled", true);
		}
		
		else if(password == confirmPassword){
			if(password.length > 5 && password.length <= 15){
				$("#message").html("Password match").css("color", "green");
				$("#submit").prop("disabled", false);
			
			} else {
				$("#message").html("Minimum of 6, max of 15 characters").css("color", "red");
				$("#submit").prop("disabled", true);
			}
			
		} else {
			$("#message").html("Password not match").css("color", "red");
			$("#submit").prop("disabled", true);
		}
	});
}

function changepass(){
	$("#submit").click(function(){
		$(this).attr("disabled", true);
		
		var form = $("#changepassform");
	    var url = form.attr("action");
	    
		$.ajax({
			type: "POST",
			url: url,
			data: form.serialize(),
			success: function(data){
				if(data.code == "SUCCESS"){
					swal({
						title: "Success!",
						text: "Password successfully changed.",
						icon: "success",
						buttons: false,
			            timer: 2000,
					});
					//swal("Password changed", data.message , "success");
					$("#submit").attr("disabled", false);
				
				} else {
					//swal("Invalid password", data.message , "warning");
					swal({
						title: "Invalid password!",
						text: "Invalid Password. Please check old and new passwords.",
						icon: "warning",
						buttons: false,
			            timer: 2000,
					});
					$("#submit").attr("disabled", false);
				}
			},
			error: function(XMLHttpRequest, textStatus, errorThrown) {
				swal("Unknown error occured...", "Please try again later.", "error");
				$("#submit").attr("disabled", false);
			}
		});
		
	});
}

