const express = require('express')
const router = express.Router()
// For Token
const jwt = require('jsonwebtoken')
// For encrypted password
const bcrypt = require('bcrypt');
const checkAuth = require('../../middleware/check_auth');

// Deal with file
const fileSystem = require('fs');

// Upload and store images
const multer = require('multer')
// Send mail
const mail_util = require('../../utils/mail');

const storage = multer.diskStorage({
    destination: (request, file, callback) => {
        callback(null, 'storage_user/');
    },
    filename: (request, file, callback) => {
        const avatarName = Date.now() + file.originalname;
        callback(null, avatarName);
    }
});

const uploadImage = multer({
    storage: storage,
});

// import database config
const database = require("../../config")

// ✅ Get All users
router.get("/", (request, response) => {
    var page = request.query.page;
    var page_size = request.query.page_size;

    if (page == null) page = 0;
    if (page_size == null) page_size = 25;

    const args = [
        parseInt(page_size),
        parseInt(page)
    ];

    const query = "SELECT * FROM user LIMIT ? OFFSET ?"
    database.query(query, args, (error, result) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "Database error" });
        }
        response.status(200).json({
            "error": false,
            "users": result
        })
    })
});

// ✅ Login
router.get("/login", (request, response) => {
    const email = request.query.email
    const password = request.query.password
    const query = "SELECT id, password, name, email, if(isAdmin=1,  'true', 'false') as isAdmin FROM user WHERE email = ?";
    const args = [email]
    database.query(query, args, (error, result) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "Database error" });
        }
        if (result.length == 1) {
            const dataPassword = result[0]['password'];
            // Compare two passwords
            bcrypt.compare(password, dataPassword, (err, isSame) => {
                if (err) {
                    console.error(err);
                    return response.status(500).json({ error: true, message: "Server error" });
                }
                if (isSame) {
                    jwt.sign({ email: email }, process.env.JWT_KEY, (err, token) => {
                        if (err) {
                            console.error(err);
                            return response.status(500).json({ error: true, message: "Token generation failed" });
                        }
                        response.status(200).json({
                            "id": result[0]["id"],
                            "name": result[0]["name"],
                            "email": result[0]["email"],
                            "isAdmin": result[0]["isAdmin"],
                            "error": false,
                            "message": "Successful Login",
                            "password": password,
                            "token": token
                        });
                    });
                } else {
                    return response.status(401).json({ error: true, message: "Invalid Password" });
                }
            });
        } else {
            return response.status(404).json({
                "error": true,
                "message": "Account does not exist"
            });
        }
    });
});

// ✅ Register User
router.post("/register", uploadImage.single('image'), (request, response) => {
    const name = request.body.name
    const email = request.body.email
    const password = request.body.password
    var gender = request.body.gender
    var age = request.body.age

    const checkQuery = "SELECT id FROM user WHERE email = ?"
    database.query(checkQuery, email, (error, result) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "Database error" });
        }
        if (result.length != 0) {
            return response.status(409).json({
                "error": true,
                "message": "User Already Registered"
            })
        } else {
            if (typeof gender == 'undefined' || gender == null) {
                gender = "undetermined";
            }
            if (typeof age == 'undefined' || age == null) {
                age = 0;
            }

            const file = request.file;
            var filePath = ""
            if (file != null) filePath = file.path

            if (!password || password.length < 8) {
                return response.status(400).json({ error: true, message: "Invalid Password (min 8 chars)" });
            }

            const query = "INSERT INTO user(name, email, password, gender, age, image) VALUES(?, ?, ?, ?, ?, ?)"

            bcrypt.hash(password, 10, (error, hashedPassword) => {
                if (error) {
                    console.error(error);
                    return response.status(500).json({ error: true, message: "Hashing error" });
                }

                const args = [name, email, hashedPassword, gender, age, filePath]

                database.query(query, args, (error, result) => {
                    if (error) {
                        console.error(error);
                        return response.status(500).json({ error: true, message: "Insert failed" });
                    }
                    const userQuery = "SELECT id, name, email, password, if(isAdmin=1,  'true', 'false') as isAdmin FROM user WHERE id = ?";
                    database.query(userQuery, result.insertId, (err, res) => {
                        if (err) {
                            console.error(err);
                            return response.status(500).json({ error: true, message: "Fetch user failed" });
                        }
                        return response.status(200).json({
                            "error": false,
                            "message": "Register Done",
                            "user": res[0],
                        })
                    })
                });
            });
        }
    });
});

// ✅ Delete User
router.delete("/:id", checkAuth, (request, response) => {
    const id = request.params.id;
    const query = "DELETE FROM user WHERE id = ?"
    const args = [id]

    database.query(query, args, (error, result) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "Database error" });
        }
        return response.status(200).json({ error: false, message: "Account is deleted" });
    });
});

// ✅ Update Password
router.put("/info", checkAuth, (request, response) => {
    const id = request.query.id;
    const password = request.query.password;

    if (!id || !password) {
        return response.status(400).json({ error: true, message: "id and password required" });
    }

    const query = "UPDATE user SET password = ? WHERE id = ?"

    bcrypt.hash(password, 10, (error, hashedPassword) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "Hashing error" });
        }

        const args = [hashedPassword, id]

        database.query(query, args, (error, result) => {
            if (error) {
                console.error(error);
                return response.status(500).json({ error: true, message: "Update failed" });
            }
            if (result && result.affectedRows == 1) {
                return response.status(200).json({ error: false, message: "Password is updated" })
            } else {
                return response.status(400).json({ error: true, message: "Invalid Update" })
            }
        });

    });
});

// ✅ Update image of user
router.put("/upload", checkAuth, uploadImage.single('image'), (request, response) => {
    const id = request.body.id;

    const file = request.file;
    var filePath = ""
    if (file != null) filePath = file.path

    const selectQuery = "SELECT image FROM user WHERE id = ?"
    database.query(selectQuery, id, (error, result) => {
        if (error) {
            console.error(error);
        } else {
            try {
                var image = result[0] ? result[0]['image'] : null;
                if (image) fileSystem.unlinkSync(image);
            } catch (err) {
                console.error("Can't find file in storage/pictures Path", err);
            }
        }
    });

    const query = "UPDATE user SET image = ? WHERE id = ?"
    const args = [filePath, id]

    database.query(query, args, (error, result) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "Update failed" });
        }

        if (result && result.affectedRows == 1) {
            return response.status(200).json({ error: false, message: "User Photo is updated" })
        } else {
            return response.status(400).json({ error: true, message: "Invalid Update" })
        }
    });

});

// ✅ Get Image
router.get("/getImage", (request, response) => {
    const id = request.query.id;

    const args = [id];

    const query = "SELECT image FROM user WHERE id = ?";

    database.query(query, args, (error, result) => {
        if (error) {
            console.error(error);
            return response.status(500).json({ error: true, message: "DB error" });
        }
        return response.status(200).json({
            "error": false,
            "message": "Setting Image",
            "image": result[0] ? result[0]["image"] : null,
        })
    });
});

// ✅ FINAL FIXED OTP ROUTE
router.get("/otp", (request, response) => {
    const email = request.query.email?.trim();

    if (!email) {
        return response.status(400).json({ error: true, message: "Email is required" });
    }

    const query = "SELECT email FROM user WHERE email = ?";
    database.query(query, [email], (error, result) => {
        if (error) {
            console.error("DB error:", error);
            return response.status(500).json({ error: true, message: "Database error" });
        }

        if (result && result.length === 1) {
            const otp = mail_util.getRandomInt(100000, 999999).toString();

            try {
                mail_util.sendOptMail(email, otp);
            } catch (e) {
                console.error("Mail send error:", e);
            }

            return response.status(200).json({
                error: false,
                message: "OTP sent successfully",
                email: email,
                otp_code: otp
            });
        } else {
            return response.status(404).json({ error: true, message: "Incorrect Email" });
        }
    });
});

module.exports = router;
