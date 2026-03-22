"use strict";const e=require("./request.js");exports.recharge=function(r){return e.post(`/users/recharge?amount=${encodeURIComponent(r)}`)};
