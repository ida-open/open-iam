plugins {
    id("openiam.library")
}

dependencies {
    api(project(":open-iam-api"))
    api(project(":blf-api"))
    implementation("com.unboundid.product.scim2:scim2-sdk-client:3.1.0")
}
