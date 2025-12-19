package com.codewithmosh.store.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
FILTER: This class is not used anywhere, just for learning

A class that runs before controllers and can inspect or modify HTTP requests.
Filters can intercept requests before they reach controllers and inspect or modify the response after the controller.
Spring has many built-in filters
*/
@Component
public class LoggingFilter extends OncePerRequestFilter { //called on each http request before reaching the controller, because it extends OncePerRequestFilter

    //method in a filter that runs before and after the request hits your controller
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //System.out.println("Request: " + request.getRequestURI()); // BEFORE controller
        filterChain.doFilter(request, response); // Mandatory if you want the request to continue and pass request to controller or other filters, the request is passed to the next filter, then eventually to the controller
        //System.out.println("Response: " + response.getStatus()); // AFTER controller, runs after controller has processed the request and the response is coming back.
    }
}

/*
The key to understanding filterChain.doFilter(request, response);
is to realize that this method represents the pivot point where the request moves down the filter chain toward the controller, and then the response moves up the chain back toward the client.

Here is a detailed explanation:

1. 🔑 The Role of FilterChain.doFilter(request, response)
The filterChain.doFilter(request, response) call does not mean you are sending the final response back to the client yet. Instead, it means you are delegating the responsibility for handling the request to the next component in the chain.

Delegation: It tells the Servlet Container (like Tomcat or Jetty) to:
Pass the request/response pair to the next filter in the configured chain.
If this filter is the last one, pass the request/response pair to the target resource (the Spring MVC Controller method).

2. ❓ Why Pass the HttpServletResponse Object?
You pass the HttpServletResponse object for two primary reasons:

A. The Response Object is Shared and Evolving

The HttpServletResponse object is a mutable container that will hold all the information needed
for the final response (status code, headers, body, cookies). Every component in the chain—including
your filter, subsequent filters, and the controller—uses the same single response object to build the final reply.
Before the Controller: A filter might add a security header or set a cookie before the controller runs.
In the Controller: The controller writes the response body and sets the final status code
(like 200 OK).

After the Controller (when control returns to the filter): Your filter can read the status code
set by the controller and potentially log it, or modify a header based on that status.

B. The Filter's "After" Logic

When you call filterChain.doFilter(request, response);, your filter pauses execution at that line.
Request Flow (Downstream): All code before filterChain.doFilter(...) runs as the request is moving toward the controller
(e.g., your System.out.println("Request: " + request.getRequestURI());).
Controller Execution: The call to doFilter triggers the execution of all subsequent filters and eventually the controller. The entire business logic executes here.

Response Flow (Upstream): Once the controller finishes and returns, the control comes back to your filter, resuming immediately after the filterChain.doFilter(...) line.
After-Processing: All code after filterChain.doFilter(...) runs as the response is moving away
from the controller and back up the chain (e.g., your System.out.println("Response: " + response.getStatus());).

This design is known as the "Around Advice" pattern. Your filter wraps the execution of everything that follows it.

When you call filterChain.doFilter(request, response);, you are indeed passing the reference of the single HttpServletResponse object (and the HttpServletRequest object) down the chain.
This means that every component in the flow—other filters, and finally the controller—is operating on and modifying the exact same object instance.
Before the Controller: Your filter can add a header, like response.addHeader("X-Processing-Start", time);.
In the Controller: The controller writes the HTML/JSON body and sets the status code, like response.setStatus(200); and writing the body via the output stream.
After the Controller: When control returns to your filter, you can read what the controller did, for example, response.getStatus(), and then add a final header, like response.addHeader("X-Processing-Duration", duration);.
*/