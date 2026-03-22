"use strict";const t=require("./request.js");exports.getCurrentUser=function(){return t.get("/auth/current")},exports.wxLogin=function(r){return t.post("/auth/wx-login",r)};
