import React from "react";
import ReactDOM from "react-dom/client";
import { createHashRouter, RouterProvider } from "react-router-dom";

import Root from "./root";
import Start from "./routes/start";
import Solver from "./routes/solver";

import "./index.css";

const router = createHashRouter([
    {
        path: "/",
        Component: Root,
        children: [
            {
                index: true,
                Component: Start
            },
            {
                path: "solver",
                Component: Solver
            }
        ]
    },
]);

const root = document.getElementById("root");

ReactDOM.createRoot(root).render(
    <RouterProvider router={router} />,
);