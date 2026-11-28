(function() {
  'use strict';

  angular.module('smartCanteenApp', ['ngRoute'])
    .config(['$routeProvider', '$locationProvider', function($routeProvider, $locationProvider) {
      $locationProvider.hashPrefix('');

      $routeProvider
        // Home
        .when('/', {
          templateUrl: 'views/home.html',
          controller: 'HomeController'
        })
        // Food Menu
        .when('/menu', {
          templateUrl: 'views/menu.html',
          controller: 'MenuController'
        })
        .when('/food-details/:id', {
          templateUrl: 'views/food-details.html',
          controller: 'FoodDetailsController'
        })
        // About Us & Contact
        .when('/about', {
          templateUrl: 'views/about.html'
        })
        .when('/contact', {
          templateUrl: 'views/contact.html',
          controller: 'ContactController'
        })
        // Student Module
        .when('/student/login', {
          templateUrl: 'views/student-login.html',
          controller: 'AuthController'
        })
        .when('/student/register', {
          templateUrl: 'views/student-register.html',
          controller: 'AuthController'
        })
        .when('/student/dashboard', {
          templateUrl: 'views/student-dashboard.html',
          controller: 'StudentDashboardController'
        })
        .when('/student/profile', {
          templateUrl: 'views/student-profile.html',
          controller: 'StudentProfileController'
        })
        .when('/cart', {
          templateUrl: 'views/cart.html',
          controller: 'CartController'
        })
        .when('/checkout', {
          templateUrl: 'views/checkout.html',
          controller: 'CheckoutController'
        })
        .when('/my-orders', {
          templateUrl: 'views/my-orders.html',
          controller: 'MyOrdersController'
        })
        .when('/order-tracking/:orderNumber', {
          templateUrl: 'views/order-tracking.html',
          controller: 'OrderTrackingController'
        })
        // Staff Module
        .when('/staff/login', {
          templateUrl: 'views/staff-login.html',
          controller: 'AuthController'
        })
        .when('/staff/dashboard', {
          templateUrl: 'views/staff-dashboard.html',
          controller: 'StaffDashboardController'
        })
        // Admin Module
        .when('/admin/login', {
          templateUrl: 'views/admin-login.html',
          controller: 'AuthController'
        })
        .when('/admin/dashboard', {
          templateUrl: 'views/admin-dashboard.html',
          controller: 'AdminDashboardController'
        })
        .otherwise({
          redirectTo: '/'
        });
    }])
    .run(['$rootScope', 'AuthService', 'CartService', function($rootScope, AuthService, CartService) {
      $rootScope.auth = AuthService;
      $rootScope.cartService = CartService;

      // Toast notification helper
      $rootScope.toast = {
        show: false,
        message: '',
        type: 'success'
      };

      $rootScope.showToast = function(message, type) {
        $rootScope.toast.message = message;
        $rootScope.toast.type = type || 'success';
        $rootScope.toast.show = true;
        setTimeout(function() {
          $rootScope.toast.show = false;
          $rootScope.$apply();
        }, 3200);
      };
    }]);

})();
