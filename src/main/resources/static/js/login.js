async function login() {

    const email =
        document.getElementById("email").value.trim();

    const password =
        document.getElementById("password").value;


    // =====================================================
    // CHECK EMPTY FIELDS
    // =====================================================

    if (email === "" || password === "") {

        document.getElementById("message").innerText =
            "Please enter email and password.";

        return;
    }


    try {

        // =================================================
        // STEP 1: SECURE AUTHENTICATION
        // =================================================

        const authResponse = await fetch(
            "/api/auth/login",
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    email: email,
                    password: password
                })
            }
        );


        // =================================================
        // CHECK LOGIN
        // =================================================

        if (!authResponse.ok) {

            document.getElementById("message").innerText =
                "Invalid email or password.";

            return;
        }


        // =================================================
        // STEP 2: GET LOGGED-IN USER DETAILS
        // =================================================

        const userResponse = await fetch(
            "/api/users"
        );


        if (!userResponse.ok) {

            document.getElementById("message").innerText =
                "Unable to load user details.";

            return;
        }


        const users =
            await userResponse.json();


        // =================================================
        // FIND CURRENT USER
        // =================================================

        const loggedInUser =
            users.find(
                user =>
                    user.email.toLowerCase() ===
                    email.toLowerCase()
            );


        if (!loggedInUser) {

            document.getElementById("message").innerText =
                "Unable to find user details.";

            return;
        }


        // =================================================
        // STEP 3: SAVE USER DETAILS
        // =================================================

        localStorage.setItem(
            "userId",
            loggedInUser.id
        );


        localStorage.setItem(
            "userName",
            loggedInUser.name
        );


        localStorage.setItem(
            "userEmail",
            loggedInUser.email
        );


        // =================================================
        // LOGIN SUCCESS MESSAGE
        // =================================================

        document.getElementById("message").innerText =
            "Login successful!";


        // =================================================
        // STEP 4: OPEN DASHBOARD AT THE TOP
        // =================================================

        setTimeout(
            function () {

                window.location.replace(
                    "/dashboard.html#pageTop"
                );

            },
            500
        );

    }


    // =====================================================
    // ERROR HANDLING
    // =====================================================

    catch (error) {

        console.error(
            "Login error:",
            error
        );


        document.getElementById("message").innerText =
            "Unable to connect to the server.";

    }

}