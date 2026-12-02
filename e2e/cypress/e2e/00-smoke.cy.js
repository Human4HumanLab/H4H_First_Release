// Controllo di infrastruttura, NON un test di caso d'uso: verifica solo che l'applicazione risponda.
// I test dei flussi sono scritti dal tester a partire da caso d'uso e category partition (AGENTS.md).
describe("smoke", () => {
  it("l'applicazione risponde senza errori del server", () => {
    cy.request({ url: "/", failOnStatusCode: false }).its("status").should("be.lessThan", 500);
  });
});
